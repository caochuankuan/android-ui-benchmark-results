#!/usr/bin/env python3
import argparse
import base64
import concurrent.futures
import json
import os
import re
import ssl
import time
import urllib.error
import urllib.request
from pathlib import Path

BASE_URL = "https://api.teamorouter.com/v1"
API_KEY = "sk-teamo-"
PROXY_URL = "http://127.0.0.1:7890"

SCRATCH_DIR = Path("/Users/chuankuan/.gemini/antigravity/scratch")
REF_DIR = SCRATCH_DIR / "design_refs"
OUT_DIR = SCRATCH_DIR / "benchmark_results"

PROMPT_A_COMPOSE = """你是一位资深 Android UI 工程师。请严格还原我提供的 UI 设计图，使用 Kotlin + Jetpack Compose 编写一个完整的、可直接预览的 Android 页面。

要求：
1. 精确还原设计图的布局结构、对齐方式、间距（dp）、圆角（dp）、描边、渐变、阴影、字号字重（sp）以及从图中提取的精确色值。
2. 合理处理状态栏与导航栏安全区；列表或长内容使用可滚动容器（LazyColumn / LazyRow / verticalScroll）。
3. 图标优先使用 Material Icons；特殊图形、徽章、进度条或装饰元素请用 Canvas 或自定义 Shape 绘制，图片区域用接近原图色调的渐变/矢量占位。
4. 代码必须完整可编译：包含 package（如 com.example.uireplica）、完整 import、本地 Mock 数据、主页面 @Composable 函数以及 @Preview(showBackground = true, showSystemUi = true)。
5. 严禁使用 // TODO、... 或省略任何代码。

直接输出完整单文件 Kotlin 代码，最后简述 3 点关键还原细节。"""

PROMPT_A_XML = """你是一位资深 Android UI 工程师。请严格还原我提供的 UI 设计图，使用 Android XML 布局 + Kotlin 实现一个完整的 Android 页面。

要求：
1. 精确还原设计图的布局结构、对齐方式、间距（dp）、圆角（dp）、描边、渐变、阴影、字号字重（sp）以及从图中提取的精确色值。
2. 优先使用 ConstraintLayout 控制层级，列表使用 RecyclerView，页面支持滚动；圆角、渐变、边框及特殊图形请提供对应的 drawable XML。
3. 请按文件分块输出全部完整代码，确保放入项目即可预览和运行：
   - res/values/colors.xml
   - res/drawable/*.xml（如有需要）
   - res/layout/activity_main.xml（带 tools: 预览属性）
   - res/layout/item_xxx.xml（如有列表）
   - MainActivity.kt（使用 ViewBinding 绑定视图及完整 Mock 数据 / Adapter）
4. 严禁使用 <!-- TODO -->、... 或省略任何代码。

每个文件用独立代码块输出，并在上方标明完整文件路径。"""

TRACK_B_CASES = [
    {
        "id": "b_l1_delivery",
        "name": "L1 外卖订单追踪页",
        "topic": "外卖订单实时追踪页",
        "modules": [
            "1. 顶部实时配送地图占位区域：使用矢量/渐变与 Canvas/Drawable 绘制模拟街道底图、商家起点、用户终点及骑手配送路径弧线与当前位置标记。",
            "2. 订单状态核心卡片：展示当前配送状态（如“骑手配送中”）、预计送达时间高亮倒计时，以及 4 段式订单进度条（已下单 -> 商家备餐 -> 配送中 -> 已送达）。",
            "3. 骑手信息卡片：包含骑手头像占位、姓名、服务评分标签，以及“联系骑手”、“打赏”等快捷操作按钮（点击有反馈）。",
            "4. 餐品明细与费用卡片：展示店铺名称、4 道餐品列表（含缩略图占位、名称、规格、数量、单价）、配送费与实付总价，支持点击展开/收起详细费用明细。"
        ],
    },
    {
        "id": "b_l2_smarthome",
        "name": "L2 智能家居客厅控制中心",
        "topic": "智能家居客厅控制中心",
        "modules": [
            "1. 顶部环境概览区域：展示客厅当前温度（24°C）、相对湿度（52%）、空气质量（PM2.5 优）及当前在线设备总数。",
            "2. 快捷场景模式横向切换栏：包含“回家”、“观影”、“会客”、“睡眠” 4 个场景，支持点击选中高亮，并联动下方设备默认状态切换。",
            "3. 核心设备控制双列网格：至少包含 4 个可交互设备卡片——主灯（开关 + 亮度百分比滑块实时调节）、空调（开关 + 温度加减按钮与目标温度显示）、电动窗帘（开/合/暂停三态切换）、空气净化器（开关 + 档位切换）。",
            "4. 底部快捷操作栏或全局一键总开关区域。"
        ],
    },
    {
        "id": "b_l3_finance",
        "name": "L3 个人资产与理财仪表盘",
        "topic": "个人资产与理财收益仪表盘",
        "modules": [
            "1. 总资产核心卡片：展示总资产金额（支持点击眼睛图标切换明文/星号隐藏脱敏）、昨日收益与累计收益率（带正负涨跌色彩语义标识）。",
            "2. 数据可视化区域：使用 Canvas 或自定义 Drawable 绘制近 7 日/近 1 月收益走势折线图（含渐变填充与时间周期 Tab 切换），以及资产分布环形比例图（现金、固收、权益）。",
            "3. 快捷功能入口栏：转入、转出、定投计划、收益账单 4 个操作入口。",
            "4. 持仓产品列表：展示 4 个不同类型理财产品（名称、风险标签、持有金额、最新日收益与收益率），支持按收益/金额排序切换。"
        ],
    },
]

TRACK_A_IMAGES = [
    {"id": "a_l1_home", "name": "L1 PixelMusic 发现首页", "file": "modern_l1_music_home.png"},
    {"id": "a_l2_playing", "name": "L2 Now Playing 沉浸播放页", "file": "modern_l2_now_playing.png"},
    {"id": "a_l3_eq", "name": "L3 Equalizer 频段与波浪旋钮", "file": "modern_l3_equalizer.png"},
]


def make_b_compose_prompt(case):
    mods = "\n".join("  " + m for m in case["modules"])
    return f"""你是一位兼具产品审美与工程能力的 Android UI/UX 设计师兼开发工程师。请根据以下需求，自主设计并实现一个完整、精致的 Android 页面（使用 Kotlin + Jetpack Compose）。

产品需求：
- 页面主题：{case['topic']}
- 核心功能模块：
{mods}

要求：
1. 自主构建协调的配色方案、排版层级、留白间距与圆角规范，注重视觉质感与细节。
2. 页面内的核心交互（如切换、开关、滑块、展开收起、排序等）需通过 remember / mutableStateOf 实现真实状态响应与过渡动画。
3. 代码必须完整可编译：包含 package、完整 import、配色常量、Mock 数据、主页面 Composable、子组件拆分及 @Preview(showBackground = true, showSystemUi = true)。
4. 严禁使用 // TODO、... 或省略任何代码。

先用 3~5 句话简述设计思路，再输出完整单文件 Kotlin 代码。"""


def make_b_xml_prompt(case):
    mods = "\n".join("  " + m for m in case["modules"])
    return f"""你是一位兼具产品审美与工程能力的 Android UI/UX 设计师兼开发工程师。请根据以下需求，自主设计并实现一个完整、精致的 Android 页面（使用 Android XML 布局 + Kotlin）。

产品需求：
- 页面主题：{case['topic']}
- 核心功能模块：
{mods}

要求：
1. 自主构建协调的配色方案、排版层级、留白间距与圆角规范，合理使用 ConstraintLayout、自定义 drawable 或自定义 View 提升视觉质感。
2. 在 MainActivity.kt 中通过 ViewBinding 实现核心交互逻辑（点击切换、状态更新、数值联动等）与完整 Mock 数据。
3. 请按文件分块输出全部完整代码，确保放入项目即可编译预览：
   - res/values/colors.xml
   - res/drawable/*.xml
   - res/layout/activity_main.xml（带 tools: 预览属性）
   - res/layout/item_xxx.xml（如有列表）
   - MainActivity.kt（及必要的自定义 View，如有）
4. 严禁使用 <!-- TODO -->、... 或省略任何代码。

先用 3~5 句话简述设计思路，再按文件路径分块输出完整代码。"""


def build_opener():
    proxy_handler = urllib.request.ProxyHandler({"http": PROXY_URL, "https": PROXY_URL})
    ctx = ssl.create_default_context()
    https_handler = urllib.request.HTTPSHandler(context=ctx)
    return urllib.request.build_opener(proxy_handler, https_handler)


OPENER = build_opener()


def fetch_models():
    req = urllib.request.Request(
        f"{BASE_URL}/models",
        headers={"Authorization": f"Bearer {API_KEY}", "User-Agent": "AndroidUIBench/1.0"},
    )
    with OPENER.open(req, timeout=30) as resp:
        data = json.loads(resp.read().decode("utf-8"))
    return [m["id"] for m in data.get("data", []) if m.get("id")]


def call_chat(model_id, messages, timeout=300):
    payload = {
        "model": model_id,
        "messages": messages,
        "temperature": 0.3,
        "max_tokens": 32768,
        "stream": True,
    }
    body = json.dumps(payload).encode("utf-8")
    req = urllib.request.Request(
        f"{BASE_URL}/chat/completions",
        data=body,
        headers={
            "Authorization": f"Bearer {API_KEY}",
            "Content-Type": "application/json",
            "User-Agent": "AndroidUIBench/1.0",
        },
        method="POST",
    )
    content_parts = []
    reasoning_parts = []
    finish_reason = None
    usage = {}
    with OPENER.open(req, timeout=timeout) as resp:
        for raw_line in resp:
            line = raw_line.decode("utf-8", errors="replace").strip()
            if not line or not line.startswith("data:"):
                continue
            data_str = line[5:].strip()
            if data_str == "[DONE]":
                break
            try:
                chunk = json.loads(data_str)
            except Exception:
                continue
            if chunk.get("usage"):
                usage = chunk["usage"]
            choices = chunk.get("choices") or []
            if choices:
                ch = choices[0]
                if ch.get("finish_reason"):
                    finish_reason = ch["finish_reason"]
                delta = ch.get("delta") or {}
                if delta.get("content"):
                    content_parts.append(delta["content"])
                if delta.get("reasoning_content"):
                    reasoning_parts.append(delta["reasoning_content"])
    return {
        "choices": [{
            "index": 0,
            "finish_reason": finish_reason,
            "message": {
                "role": "assistant",
                "content": "".join(content_parts),
                "reasoning_content": "".join(reasoning_parts),
            },
        }],
        "usage": usage,
    }


def encode_image_b64(img_path):
    with open(img_path, "rb") as f:
        return base64.b64encode(f.read()).decode("ascii")


def analyze_output(text, framework):
    code_blocks = re.findall(r"```([a-zA-Z0-9_-]*)\n(.*?)```", text, flags=re.DOTALL)
    has_todo = bool(re.search(r"//\s*TODO|<!--\s*TODO|\.\.\.\s*(?:省略|omitted|rest of)", text, flags=re.IGNORECASE))
    has_preview = "@Preview" in text if framework == "compose" else ("tools:" in text or "ViewBinding" in text or "ActivityMainBinding" in text)
    total_code_chars = sum(len(b[1]) for b in code_blocks)
    return {
        "code_blocks": len(code_blocks),
        "total_chars": len(text),
        "total_code_chars": total_code_chars,
        "has_todo_or_omit": has_todo,
        "has_preview_or_binding": has_preview,
    }


def save_extracted_files(task_dir, text):
    files_dir = task_dir / "files"
    files_dir.mkdir(parents=True, exist_ok=True)
    # Match optional path header before fenced block
    pattern = re.compile(r"(?:^|\n)([^\n`]*?(?:res/[^\n`]+|MainActivity\.kt|[A-Za-z0-9_]+\.(?:kt|xml)))\s*\n+```([a-zA-Z0-9_-]*)\n(.*?)```", re.DOTALL)
    matches = list(pattern.finditer(text))
    saved = []
    if matches:
        for idx, m in enumerate(matches, 1):
            hint = m.group(1).strip().strip("`*_:# ")
            lang = m.group(2).strip().lower()
            code = m.group(3)
            # Extract clean filename
            fn_match = re.search(r"([A-Za-z0-9_./-]+\.(?:kt|xml))", hint)
            if fn_match:
                rel = fn_match.group(1).lstrip("/")
                safe_name = rel.replace("/", "__")
            else:
                ext = "xml" if "xml" in lang else "kt"
                safe_name = f"snippet_{idx}.{ext}"
            out_path = files_dir / safe_name
            out_path.write_text(code, encoding="utf-8")
            saved.append(safe_name)
    else:
        blocks = re.findall(r"```([a-zA-Z0-9_-]*)\n(.*?)```", text, flags=re.DOTALL)
        for idx, (lang, code) in enumerate(blocks, 1):
            ext = "xml" if "xml" in lang.lower() else "kt"
            safe_name = f"code_{idx}.{ext}"
            (files_dir / safe_name).write_text(code, encoding="utf-8")
            saved.append(safe_name)
    return saved


def sanitize_model_dirname(model_id):
    return re.sub(r"[^A-Za-z0-9._-]", "_", model_id)


def build_tasks():
    tasks = []
    for img in TRACK_A_IMAGES:
        img_path = REF_DIR / img["file"]
        b64 = encode_image_b64(img_path)
        for fw, prompt in [("compose", PROMPT_A_COMPOSE), ("xml", PROMPT_A_XML)]:
            tasks.append({
                "task_id": f"{img['id']}_{fw}",
                "track": "A",
                "title": img["name"],
                "framework": fw,
                "image_file": img["file"],
                "messages": [
                    {
                        "role": "user",
                        "content": [
                            {"type": "text", "text": prompt},
                            {"type": "image_url", "image_url": {"url": f"data:image/png;base64,{b64}"}},
                        ],
                    }
                ],
            })
    for case in TRACK_B_CASES:
        for fw, fn in [("compose", make_b_compose_prompt), ("xml", make_b_xml_prompt)]:
            tasks.append({
                "task_id": f"{case['id']}_{fw}",
                "track": "B",
                "title": case["name"],
                "framework": fw,
                "image_file": None,
                "messages": [{"role": "user", "content": fn(case)}],
            })
    return tasks


def run_single(model_id, task, force=False):
    mdir = OUT_DIR / sanitize_model_dirname(model_id)
    tdir = mdir / task["task_id"]
    meta_path = tdir / "meta.json"
    if meta_path.exists() and not force:
        try:
            old = json.loads(meta_path.read_text(encoding="utf-8"))
            if old.get("status") == "ok":
                return old
        except Exception:
            pass

    tdir.mkdir(parents=True, exist_ok=True)
    start = time.time()
    last_err = None
    for attempt in range(1):
        try:
            resp = call_chat(model_id, task["messages"])
            elapsed = round(time.time() - start, 2)
            choice = (resp.get("choices") or [{}])[0]
            msg = choice.get("message") or {}
            content = msg.get("content") or ""
            if isinstance(content, list):
                content = "\n".join(c.get("text", "") for c in content if isinstance(c, dict))
            usage = resp.get("usage") or {}
            analysis = analyze_output(content, task["framework"])
            saved_files = save_extracted_files(tdir, content)
            (tdir / "response.md").write_text(content, encoding="utf-8")
            (tdir / "raw.json").write_text(json.dumps(resp, ensure_ascii=False, indent=2), encoding="utf-8")
            meta = {
                "model": model_id,
                "task_id": task["task_id"],
                "track": task["track"],
                "title": task["title"],
                "framework": task["framework"],
                "image_file": task["image_file"],
                "status": "ok" if content.strip() else "empty",
                "elapsed_sec": elapsed,
                "finish_reason": choice.get("finish_reason"),
                "prompt_tokens": usage.get("prompt_tokens"),
                "completion_tokens": usage.get("completion_tokens"),
                "saved_files": saved_files,
                **analysis,
            }
            meta_path.write_text(json.dumps(meta, ensure_ascii=False, indent=2), encoding="utf-8")
            return meta
        except urllib.error.HTTPError as e:
            err_body = e.read().decode("utf-8", errors="replace")[:500]
            last_err = f"HTTP {e.code}: {err_body}"
            # Do not retry 400 (often unsupported vision or invalid param)
            if e.code in (400, 401, 403, 404, 422):
                break
            time.sleep(2)
        except Exception as e:
            last_err = str(e)
            time.sleep(2)

    elapsed = round(time.time() - start, 2)
    meta = {
        "model": model_id,
        "task_id": task["task_id"],
        "track": task["track"],
        "title": task["title"],
        "framework": task["framework"],
        "image_file": task["image_file"],
        "status": "error",
        "error": last_err,
        "elapsed_sec": elapsed,
    }
    meta_path.write_text(json.dumps(meta, ensure_ascii=False, indent=2), encoding="utf-8")
    return meta


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--models", nargs="*", help="Optional subset of model IDs")
    parser.add_argument("--workers", type=int, default=6)
    parser.add_argument("--force", action="store_true")
    args = parser.parse_args()

    OUT_DIR.mkdir(parents=True, exist_ok=True)
    models = args.models if args.models else [m for m in fetch_models() if m != "kimi-k3.1-pro[1M]"]
    (OUT_DIR / "models.json").write_text(json.dumps(models, indent=2), encoding="utf-8")
    tasks = build_tasks()
    print(f"Models: {len(models)}, Tasks per model: {len(tasks)}, Total jobs: {len(models) * len(tasks)}")

    jobs = [(m, t) for t in tasks for m in models]
    done = 0
    ok_cnt = 0
    err_cnt = 0

    with concurrent.futures.ThreadPoolExecutor(max_workers=args.workers) as pool:
        future_map = {pool.submit(run_single, m, t, args.force): (m, t) for m, t in jobs}
        for fut in concurrent.futures.as_completed(future_map):
            m, t = future_map[fut]
            res = fut.result()
            done += 1
            if res.get("status") == "ok":
                ok_cnt += 1
                print(f"[{done}/{len(jobs)}] OK  {m} | {t['task_id']} ({res['elapsed_sec']}s, {res['total_code_chars']} chars)")
            else:
                err_cnt += 1
                print(f"[{done}/{len(jobs)}] ERR {m} | {t['task_id']} -> {res.get('error', res.get('status'))[:120]}")

    print(f"Finished. OK={ok_cnt}, ERR={err_cnt}")


if __name__ == "__main__":
    main()
