from pathlib import Path
from statistics import median
import xml.etree.ElementTree as ET

from PIL import Image, ImageOps


ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / "app/src/main/res"
OUTPUT = RES / "drawable-nodpi"


def main():
    with Image.open(ROOT / "reference.png") as source:
        image = source.convert("RGB")

    if image.size != (341, 581):
        raise ValueError(f"需要 341 × 581 的参考图，当前尺寸为 {image.size}")

    OUTPUT.mkdir(parents=True, exist_ok=True)
    regions = {
        "cover_jind": (16, 138, 132, 254),
        "cover_zikar": (141, 138, 257, 254),
        "cover_attach": (32, 518, 72, 560),
        "mix_collage": (232, 452, 315, 491),
        "brand_mark": (31, 12, 54, 35),
        "cloud_mark": (260, 16, 279, 32),
        "settings_mark": (301, 15, 318, 32),
    }
    for name, bounds in regions.items():
        image.crop(bounds).save(OUTPUT / f"{name}.png")

    visible = image.crop((272, 143, 338, 248))
    cover = Image.new("RGB", (105, 105))
    cover.paste(visible, (0, 0))
    missing_width = cover.width - visible.width
    extension = ImageOps.mirror(visible).crop((0, 0, missing_width, 105))
    cover.paste(extension, (visible.width, 0))
    cover.save(OUTPUT / "cover_mangda.png")

    samples = {
        "page": (160, 90),
        "frame": (1, 300),
        "butter": (135, 22),
        "neutral": (289, 111),
        "mint": (260, 359),
        "daily_start": (18, 488),
        "daily_end": (323, 487),
        "daily_body": (170, 508),
        "track_surface": (185, 530),
    }
    colors_file = RES / "values/colors.xml"
    tree = ET.parse(colors_file)
    for color in tree.getroot().findall("color"):
        name = color.attrib["name"]
        if name in samples:
            x, y = samples[name]
            pixels = list(image.crop((x - 1, y - 1, x + 2, y + 2)).getdata())
            rgb = [int(median(channel)) for channel in zip(*pixels)]
            color.text = "#{:02X}{:02X}{:02X}".format(*rgb)
    ET.indent(tree, space="    ")
    tree.write(colors_file, encoding="utf-8", xml_declaration=True)


if __name__ == "__main__":
    main()
