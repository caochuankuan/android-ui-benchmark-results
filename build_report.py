#!/usr/bin/env python3
import json
from pathlib import Path

OUT_DIR = Path("/Users/chuankuan/.gemini/antigravity/scratch/benchmark_results")
SHOT_DIR = OUT_DIR / "screenshots"
APP_DIR = Path("/Users/chuankuan/.gemini/antigravity/scratch/AndroidUIBenchmarkApp")
REPORT_PATH = OUT_DIR / "index.html"


def load_results():
    models_file = OUT_DIR / "models.json"
    models = json.loads(models_file.read_text(encoding="utf-8")) if models_file.exists() else []
    compile_errors = {}
    ce_file = APP_DIR / "compile_errors.json"
    if ce_file.exists():
        compile_errors = json.loads(ce_file.read_text(encoding="utf-8"))
    entries_meta = {}
    ef = APP_DIR / "entries.json"
    if ef.exists():
        for e in json.loads(ef.read_text(encoding="utf-8")).get("entries", []):
            entries_meta[e["id"]] = e
    native_set = set()
    nf = APP_DIR / "native_compiled.json"
    if nf.exists():
        native_set = set(json.loads(nf.read_text(encoding="utf-8")))

    records = []
    for mdir in sorted(OUT_DIR.iterdir()):
        if not mdir.is_dir() or mdir.name == "screenshots":
            continue
        for tdir in sorted(mdir.iterdir()):
            if not tdir.is_dir():
                continue
            meta_file = tdir / "meta.json"
            if not meta_file.exists():
                continue
            meta = json.loads(meta_file.read_text(encoding="utf-8"))
            resp_file = tdir / "response.md"
            meta["response_md"] = resp_file.read_text(encoding="utf-8") if resp_file.exists() else ""
            files = {}
            fdir = tdir / "files"
            if fdir.exists():
                for fp in sorted(fdir.iterdir()):
                    if fp.is_file():
                        files[fp.name] = fp.read_text(encoding="utf-8")
            meta["files"] = files
            eid = f"{meta['model']}__{meta['task_id']}"
            shot_file = SHOT_DIR / f"{eid}.png"
            meta["screenshot"] = f"screenshots/{eid}.png" if shot_file.exists() else None
            meta["compile_error"] = compile_errors.get(eid)
            em = entries_meta.get(eid, {})
            meta["is_native"] = eid in native_set
            meta["patched"] = bool(em.get("patched", False))
            meta["patch_notes"] = em.get("patch_notes", [])
            records.append(meta)

    return models, records


def main():
    models, records = load_results()
    payload = {"models": models, "records": records}
    data_json = json.dumps(payload, ensure_ascii=False).replace("</", "<\\/")

    html_text = f"""<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Android UI 模型横向评测结果看板（含真机实拍截图）</title>
  <style>
    :root {{
      --bg: #0f1117;
      --surface: #181b24;
      --surface-2: #202431;
      --border: #2b3040;
      --text: #e6e9f0;
      --muted: #9aa3b2;
      --accent: #6366f1;
      --green: #10b981;
      --red: #ef4444;
      --amber: #f59e0b;
      --code-bg: #11131a;
      --radius: 12px;
    }}
    * {{ box-sizing: border-box; margin: 0; padding: 0; }}
    body {{
      font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "PingFang SC", sans-serif;
      background: var(--bg); color: var(--text); line-height: 1.55; padding: 28px 20px 64px;
    }}
    .container {{ max-width: 1320px; margin: 0 auto; }}
    header {{ margin-bottom: 24px; border-bottom: 1px solid var(--border); padding-bottom: 16px; display: flex; justify-content: space-between; align-items: flex-end; flex-wrap: wrap; gap: 12px; }}
    h1 {{ font-size: 22px; font-weight: 700; }}
    .sub {{ color: var(--muted); font-size: 13px; margin-top: 4px; }}
    .stats-bar {{ display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); gap: 12px; margin-bottom: 22px; }}
    .stat-card {{ background: var(--surface); border: 1px solid var(--border); border-radius: var(--radius); padding: 14px 16px; }}
    .stat-label {{ font-size: 12px; color: var(--muted); }}
    .stat-val {{ font-size: 22px; font-weight: 700; margin-top: 4px; }}

    .panel {{ background: var(--surface); border: 1px solid var(--border); border-radius: var(--radius); padding: 16px; margin-bottom: 22px; overflow-x: auto; }}
    .panel h2 {{ font-size: 16px; margin-bottom: 12px; }}
    table {{ width: 100%; border-collapse: collapse; font-size: 13px; }}
    th, td {{ padding: 9px 10px; border-bottom: 1px solid var(--border); text-align: left; white-space: nowrap; }}
    th {{ color: var(--muted); font-weight: 600; background: var(--surface-2); }}
    tr:hover td {{ background: rgba(255,255,255,0.02); }}
    .pill {{ display: inline-block; padding: 2px 8px; border-radius: 999px; font-size: 11px; font-weight: 600; }}
    .pill.ok {{ background: rgba(16,185,129,0.15); color: #6ee7b7; }}
    .pill.err {{ background: rgba(239,68,68,0.15); color: #fca5a5; }}
    .pill.warn {{ background: rgba(245,158,11,0.15); color: #fcd34d; }}
    .pill.shot {{ background: rgba(99,102,241,0.2); color: #a5b4fc; }}

    .filters {{ display: flex; flex-wrap: wrap; gap: 12px; margin-bottom: 16px; align-items: center; }}
    select, input {{
      background: var(--code-bg); color: var(--text); border: 1px solid var(--border);
      border-radius: 8px; padding: 8px 12px; font-size: 13px;
    }}
    select:disabled {{ opacity: 0.45; cursor: not-allowed; }}
    .filter-switch {{
      display: inline-flex; align-items: center; gap: 8px; padding: 7px 11px;
      background: var(--surface-2); border: 1px solid var(--border); border-radius: 8px;
      color: var(--text); font-size: 13px; cursor: pointer; user-select: none;
    }}
    .filter-switch input {{
      position: absolute; width: 1px; height: 1px; opacity: 0; pointer-events: none;
    }}
    .filter-switch-track {{
      position: relative; width: 34px; height: 20px; flex: 0 0 auto;
      border-radius: 999px; background: #3a4052; transition: background 0.18s ease;
    }}
    .filter-switch-track::after {{
      content: ""; position: absolute; top: 3px; left: 3px; width: 14px; height: 14px;
      border-radius: 50%; background: #fff; transition: transform 0.18s ease;
      box-shadow: 0 1px 3px rgba(0,0,0,0.35);
    }}
    .filter-switch input:checked + .filter-switch-track {{ background: var(--accent); }}
    .filter-switch input:checked + .filter-switch-track::after {{ transform: translateX(14px); }}
    .filter-switch input:focus-visible + .filter-switch-track {{ outline: 2px solid #a5b4fc; outline-offset: 2px; }}
    .detail-grid {{ display: grid; grid-template-columns: repeat(auto-fit, minmax(560px, 1fr)); gap: 16px; }}
    .detail-grid.shots-only {{ grid-template-columns: repeat(auto-fill, minmax(220px, 1fr)); align-items: start; }}
    @media (max-width: 640px) {{ .detail-grid {{ grid-template-columns: 1fr; }} }}
    .result-card {{ background: var(--surface); border: 1px solid var(--border); border-radius: var(--radius); overflow: hidden; display: flex; flex-direction: column; }}
    .result-head {{ padding: 12px 16px; background: var(--surface-2); border-bottom: 1px solid var(--border); display: flex; justify-content: space-between; align-items: center; gap: 10px; flex-wrap: wrap; }}
    .result-title {{ font-weight: 600; font-size: 14px; }}
    .result-meta {{ font-size: 12px; color: var(--muted); display: flex; gap: 6px; flex-wrap: wrap; align-items: center; }}
    .result-body {{ display: flex; flex-direction: row; min-height: 360px; }}
    @media (max-width: 720px) {{ .result-body {{ flex-direction: column; }} }}
    .shot-pane {{ width: 210px; flex-shrink: 0; background: #0a0c10; border-right: 1px solid var(--border); padding: 10px; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 6px; }}
    .shot-pane img {{ max-width: 100%; max-height: 400px; border-radius: 8px; border: 1px solid var(--border); cursor: zoom-in; }}
    .shot-cap {{ font-size: 11px; color: var(--muted); }}
    .detail-grid.shots-only .result-head {{ padding: 10px 12px; }}
    .detail-grid.shots-only .result-meta,
    .detail-grid.shots-only .shot-cap {{ display: none; }}
    .detail-grid.shots-only .result-body {{ display: block; min-height: 0; }}
    .detail-grid.shots-only .shot-pane {{ width: 100%; min-height: 0; border-right: 0; padding: 12px; }}
    .detail-grid.shots-only .shot-pane img {{ width: 100%; max-height: none; }}
    .empty-state {{
      grid-column: 1 / -1; padding: 44px 20px; text-align: center; color: var(--muted);
      background: var(--surface); border: 1px dashed var(--border); border-radius: var(--radius);
    }}
    .code-pane {{ flex: 1; min-width: 0; display: flex; flex-direction: column; }}
    .file-tabs {{ display: flex; gap: 6px; padding: 8px 12px; background: #141720; border-bottom: 1px solid var(--border); overflow-x: auto; }}
    .file-tab {{ background: var(--surface-2); color: var(--muted); border: 1px solid var(--border); border-radius: 6px; padding: 4px 10px; font-size: 12px; cursor: pointer; white-space: nowrap; }}
    .file-tab.active {{ background: var(--accent); color: #fff; border-color: var(--accent); }}
    pre {{
      background: var(--code-bg); padding: 14px 16px; font-family: ui-monospace, SFMono-Regular, Menlo, monospace;
      font-size: 12px; line-height: 1.55; color: #d6deeb; white-space: pre-wrap; word-break: break-word;
      max-height: 460px; overflow-y: auto; margin: 0; flex: 1;
    }}
    .ref-preview {{ display: flex; align-items: center; gap: 14px; margin-bottom: 16px; background: var(--surface-2); padding: 12px; border-radius: 10px; border: 1px solid var(--border); }}
    .ref-preview img {{ height: 160px; border-radius: 6px; border: 1px solid var(--border); cursor: zoom-in; }}

    .modal {{ display: none; position: fixed; inset: 0; background: rgba(0,0,0,0.85); z-index: 999; align-items: center; justify-content: center; padding: 24px; cursor: zoom-out; }}
    .modal.open {{ display: flex; }}
    .modal img {{ max-height: 92vh; max-width: 92vw; border-radius: 10px; box-shadow: 0 20px 60px rgba(0,0,0,0.6); }}
  </style>
</head>
<body>
  <div class="container">
    <header>
      <div>
        <h1>Android UI 模型横向评测结果看板（含真机实拍截图）</h1>
        <p class="sub">自动化测试结果归档 · Compose & XML 双栈 · 真实 Gradle 编译验证 + 真机渲染截图</p>
      </div>
    </header>

    <div class="stats-bar" id="statsBar"></div>

    <div class="panel">
      <h2>模型综合表现汇总表</h2>
      <table>
        <thead>
          <tr>
            <th>模型 ID</th>
            <th>赛道 A 生成</th>
            <th>赛道 B 生成</th>
            <th>真机编译通过 & 截图</th>
            <th>平均耗时 (s)</th>
            <th>平均代码长度</th>
            <th>无 TODO/省略率</th>
          </tr>
        </thead>
        <tbody id="summaryBody"></tbody>
      </table>
    </div>

    <div class="panel">
      <h2 id="detailsTitle">逐题横向对比（真机截图 + 源码）</h2>
      <div class="filters">
        <label>选择题目：
          <select id="taskSelect" onchange="renderDetails()"></select>
        </label>
        <label>筛选模型：
          <input id="modelSearch" type="text" placeholder="输入模型名过滤，如 claude / gpt / gemini" oninput="renderDetails()" />
        </label>
        <label id="statusFilterLabel">状态：
          <select id="statusFilter" onchange="renderDetails()">
            <option value="all">全部</option>
            <option value="shot">仅看真机已截图</option>
            <option value="ok">仅生成成功</option>
            <option value="error">仅生成失败</option>
          </select>
        </label>
        <label class="filter-switch" title="开启后只展示有真机截图的模型，不展示源码和完整回复">
          <input id="screenshotsOnlyToggle" type="checkbox" aria-label="仅展示截图" onchange="renderDetails()" />
          <span class="filter-switch-track" aria-hidden="true"></span>
          <span>仅展示截图</span>
        </label>
      </div>
      <div id="refPreviewBox"></div>
      <div class="detail-grid" id="detailGrid"></div>
    </div>
  </div>

  <div class="modal" id="imgModal" onclick="this.classList.remove('open')">
    <img id="modalImg" src="" alt="放大预览" />
  </div>

  <script>
    const DATA = {data_json};
    const records = DATA.records || [];

    function openZoom(src) {{
      document.getElementById("modalImg").src = src;
      document.getElementById("imgModal").classList.add("open");
    }}

    function renderSummary() {{
      const models = Array.from(new Set(records.map(r => r.model)));
      const okRecords = records.filter(r => r.status === "ok");
      const shotRecords = records.filter(r => r.screenshot);
      document.getElementById("statsBar").innerHTML = `
        <div class="stat-card"><div class="stat-label">参测模型数</div><div class="stat-val">${{models.length}}</div></div>
        <div class="stat-card"><div class="stat-label">总评测任务数</div><div class="stat-val">${{records.length}}</div></div>
        <div class="stat-card"><div class="stat-label">API 生成成功</div><div class="stat-val" style="color:var(--green)">${{okRecords.length}}</div></div>
        <div class="stat-card"><div class="stat-label">真机编译并截图</div><div class="stat-val" style="color:#a5b4fc">${{shotRecords.length}}</div></div>
      `;

      const tbody = document.getElementById("summaryBody");
      tbody.innerHTML = models.map(m => {{
        const mr = records.filter(r => r.model === m);
        const aList = mr.filter(r => r.track === "A");
        const bList = mr.filter(r => r.track === "B");
        const aOk = aList.filter(r => r.status === "ok").length;
        const bOk = bList.filter(r => r.status === "ok").length;
        const shotCnt = mr.filter(r => r.screenshot).length;
        const okMr = mr.filter(r => r.status === "ok");
        const avgTime = okMr.length ? (okMr.reduce((s, r) => s + (r.elapsed_sec || 0), 0) / okMr.length).toFixed(1) : "-";
        const avgChars = okMr.length ? Math.round(okMr.reduce((s, r) => s + (r.total_code_chars || 0), 0) / okMr.length) : "-";
        const noTodo = okMr.length ? Math.round(okMr.filter(r => !r.has_todo_or_omit).length / okMr.length * 100) + "%" : "-";
        return `<tr>
          <td><strong>${{m}}</strong></td>
          <td>${{aOk}} / ${{aList.length}}</td>
          <td>${{bOk}} / ${{bList.length}}</td>
          <td><strong>${{shotCnt}}</strong> / ${{mr.length}}</td>
          <td>${{avgTime}}</td>
          <td>${{avgChars}}</td>
          <td>${{noTodo}}</td>
        </tr>`;
      }}).join("");
    }}

    function initTaskSelect() {{
      const map = new Map();
      records.forEach(r => {{
        if (!map.has(r.task_id)) map.set(r.task_id, `[赛道${{r.track}}] ${{r.title}} (${{r.framework.toUpperCase()}})`);
      }});
      const sel = document.getElementById("taskSelect");
      sel.innerHTML = Array.from(map.entries()).map(([id, label]) => `<option value="${{id}}">${{label}}</option>`).join("");
    }}

    function switchTab(cardIdx, tabIdx, content) {{
      const pre = document.getElementById(`pre-${{cardIdx}}`);
      pre.textContent = content;
      const tabs = document.querySelectorAll(`#tabs-${{cardIdx}} .file-tab`);
      tabs.forEach((t, i) => t.classList.toggle("active", i === tabIdx));
    }}

    const cardContentStore = {{}};

    function renderDetails() {{
      const taskId = document.getElementById("taskSelect").value;
      const q = document.getElementById("modelSearch").value.trim().toLowerCase();
      const st = document.getElementById("statusFilter").value;
      const shotsOnly = document.getElementById("screenshotsOnlyToggle").checked;

      document.getElementById("statusFilter").disabled = shotsOnly;
      document.getElementById("statusFilterLabel").style.opacity = shotsOnly ? "0.45" : "";
      document.getElementById("detailsTitle").textContent = shotsOnly
        ? "逐题横向对比（仅真机截图）"
        : "逐题横向对比（真机截图 + 源码）";

      const list = records.filter(r =>
        r.task_id === taskId &&
        (!q || r.model.toLowerCase().includes(q)) &&
        (shotsOnly
          ? !!r.screenshot
          : (st === "all" || (st === "shot" ? !!r.screenshot : r.status === st)))
      );
      // Sort screenshot items first
      list.sort((a, b) => (b.screenshot ? 1 : 0) - (a.screenshot ? 1 : 0));

      const refBox = document.getElementById("refPreviewBox");
      const firstWithImg = list.find(r => r.image_file);
      if (firstWithImg) {{
        refBox.innerHTML = `<div class="ref-preview">
          <img src="../design_refs/${{firstWithImg.image_file}}" alt="参考图" onclick="openZoom(this.src)" />
          <div><strong>参考设计图（点击放大）</strong><div style="font-size:12px;color:var(--muted);margin-top:4px;">${{firstWithImg.title}} · ${{firstWithImg.image_file}}</div></div>
        </div>`;
      }} else {{
        refBox.innerHTML = "";
      }}

      const grid = document.getElementById("detailGrid");
      grid.classList.toggle("shots-only", shotsOnly);
      if (!list.length) {{
        grid.innerHTML = '<div class="empty-state">当前筛选下没有可展示的截图</div>';
        return;
      }}
      grid.innerHTML = list.map((r, idx) => {{
        if (shotsOnly) {{
          return `<div class="result-card">
            <div class="result-head"><div class="result-title">${{r.model}}</div></div>
            <div class="result-body">
              <div class="shot-pane">
                <img src="${{r.screenshot}}" alt="${{r.model}} 截图" onclick="openZoom(this.src)" />
              </div>
            </div>
          </div>`;
        }}
        if (r.status !== "ok") {{
          return `<div class="result-card">
            <div class="result-head">
              <div class="result-title">${{r.model}}</div>
              <div class="result-meta"><span class="pill err">生成失败</span><span>${{r.elapsed_sec || 0}}s</span></div>
            </div>
            <pre style="color:#fca5a5;">${{r.error || r.status}}</pre>
          </div>`;
        }}
        const fileEntries = Object.entries(r.files || {{}});
        const tabs = [["完整回复 (Markdown)", r.response_md || ""], ...fileEntries];
        cardContentStore[idx] = tabs.map(t => t[1]);
        const tabHtml = tabs.map((t, ti) =>
          `<button class="file-tab ${{ti === 0 ? 'active' : ''}}" onclick="switchTab(${{idx}}, ${{ti}}, cardContentStore[${{idx}}][${{ti}}])">${{t[0]}}</button>`
        ).join("");
        const todoBadge = r.has_todo_or_omit ? '<span class="pill warn">含TODO/省略</span>' : '<span class="pill ok">无省略</span>';
        const patchNotes = (r.patch_notes && r.patch_notes.length) ? r.patch_notes.join("；") : "";
        const shotBadge = r.screenshot
          ? (r.patched
              ? `<span class="pill warn" title="${{patchNotes}}">修复后编译 ✓</span>`
              : (r.is_native ? '<span class="pill ok">原生直出编译 ✓</span>' : '<span class="pill shot">已编译截图 ✓</span>'))
          : (r.compile_error ? '<span class="pill err">编译未通过</span>' : '<span class="pill warn">未入包</span>');
        const patchBanner = (r.patched && patchNotes) ? `<div style="padding:6px 12px;background:rgba(245,158,11,0.12);border-bottom:1px solid var(--border);font-size:11px;color:#fcd34d;">修复标记：${{patchNotes}}</div>` : "";
        const shotPane = r.screenshot
          ? `<div class="shot-pane"><img src="${{r.screenshot}}" alt="${{r.model}} 截图" onclick="openZoom(this.src)" /><span class="shot-cap">真机实拍（点击放大）</span></div>`
          : `<div class="shot-pane"><span class="shot-cap" style="text-align:center;">${{r.compile_error ? '编译失败<br/>无截图' : '未提取到可编译入口'}}</span></div>`;
        return `<div class="result-card">
          <div class="result-head">
            <div class="result-title">${{r.model}}</div>
            <div class="result-meta">
              ${{shotBadge}}
              <span class="pill ok">${{r.elapsed_sec}}s</span>
              <span>${{r.total_code_chars}} chars</span>
              ${{todoBadge}}
            </div>
          </div>
          ${{patchBanner}}
          <div class="result-body">
            ${{shotPane}}
            <div class="code-pane">
              <div class="file-tabs" id="tabs-${{idx}}">${{tabHtml}}</div>
              <pre id="pre-${{idx}}"></pre>
            </div>
          </div>
        </div>`;
      }}).join("");

      if (!shotsOnly) {{
        list.forEach((r, idx) => {{
          if (r.status === "ok") {{
            document.getElementById(`pre-${{idx}}`).textContent = cardContentStore[idx][0];
          }}
        }});
      }}
    }}

    renderSummary();
    initTaskSelect();
    renderDetails();
  </script>
</body>
</html>
"""
    REPORT_PATH.write_text(html_text, encoding="utf-8")
    print(f"Generated report: {REPORT_PATH} ({len(records)} records)")


if __name__ == "__main__":
    main()
