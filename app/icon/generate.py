#!/usr/bin/env python3
"""Deterministically export Bitmapji launcher assets from the original artwork.

Requires the Pillow version in requirements.txt. --check performs no writes.
"""
import argparse
from collections import Counter
import hashlib
import io
import json
import math
from pathlib import Path
import xml.etree.ElementTree as ET

from PIL import Image, ImageChops, ImageDraw, ImageFilter, ImageFont

HERE = Path(__file__).resolve().parent
APP = HERE.parent
RES = APP / 'src/main/res'
INK = (20, 34, 50)
DENSITIES = {'mdpi': (48, 108), 'hdpi': (72, 162), 'xhdpi': (96, 216),
             'xxhdpi': (144, 324), 'xxxhdpi': (192, 432)}
ANDROID = '{http://schemas.android.com/apk/res/android}'
SOURCE_SHA256 = '2c5722c04fc17a40d1bab794f11803a6f54606705a404085f013880f37adf39e'


def require(condition, message):
    if not condition:
        raise ValueError(message)


def png(image):
    output = io.BytesIO()
    image.save(output, 'PNG', optimize=False, compress_level=9)
    return output.getvalue()


def matte(source):
    """Keep the interior opaque; unmatte only the outside antialiased edge."""
    red, green, _ = source.split()
    bright = ImageChops.lighter(red, green)
    shape = bright.point([255 if value > 80 else 0 for value in range(256)])
    outside = shape.copy()
    ImageDraw.floodfill(outside, (0, 0), 128)
    # Closed eyes and mouth belong to the foreground, not to the exterior.
    silhouette = outside.point([0 if value == 128 else 255 for value in range(256)])
    interior = silhouette.filter(ImageFilter.MinFilter(5))
    expanded = silhouette.filter(ImageFilter.MaxFilter(3))
    ring = ImageChops.subtract(expanded, interior)
    background = Counter(source.crop((0, 0, source.width, 80)).getdata()).most_common(1)[0][0]
    result = source.convert('RGBA')
    result.putalpha(interior)
    src, dst, inside, edge = source.load(), result.load(), interior.load(), ring.load()
    if src is None or dst is None or inside is None or edge is None:
        raise ValueError('Cannot access image pixels')
    offsets = sorted(((x, y) for x in range(-5, 6) for y in range(-5, 6)),
                     key=lambda p: (p[0] ** 2 + p[1] ** 2, p))
    box = ring.getbbox()
    if box is None:
        raise ValueError('No foreground silhouette found')
    for y in range(box[1], box[3]):
        for x in range(box[0], box[2]):
            if not edge[x, y]:
                continue
            nearest = next(((x + dx, y + dy) for dx, dy in offsets
                            if 0 <= x + dx < source.width and 0 <= y + dy < source.height
                            and inside[x + dx, y + dy]), None)
            if nearest is None:
                continue
            target = src[nearest]
            delta = tuple(target[i] - background[i] for i in range(3))
            denom = sum(d * d for d in delta)
            if not denom:
                continue
            color = src[x, y]
            alpha = max(0.0, min(1.0, sum((color[i] - background[i]) * delta[i]
                                        for i in range(3)) / denom))
            if alpha < 0.025:
                continue
            unmatted = tuple(max(0, min(255, round((color[i] - (1 - alpha) * background[i]) / alpha)))
                             for i in range(3))
            dst[x, y] = (*unmatted, round(alpha * 255))
    return result


def envelope(alpha):
    """Row extrema suffice to measure the farthest silhouette point."""
    data = alpha.tobytes()
    points = []
    for y in range(alpha.height):
        xs = [x for x, value in enumerate(data[y * alpha.width:(y + 1) * alpha.width]) if value >= 16]
        if xs:
            points.extend([(xs[0] + 0.5, y + 0.5), (xs[-1] + 0.5, y + 0.5)])
    require(bool(points), 'Empty alpha mask')
    return points


def fit(foreground):
    points = envelope(foreground.getchannel('A'))
    box = foreground.getbbox()
    if box is None:
        raise ValueError('Empty foreground')
    center = ((box[0] + box[2]) / 2, (box[1] + box[3]) / 2)
    step = max(foreground.size) / 4
    def radius2(point):
        return max((x - point[0]) ** 2 + (y - point[1]) ** 2 for x, y in points)
    while step > 0.025:
        center = min(((center[0] + dx * step, center[1] + dy * step)
                      for dx in (-1, 0, 1) for dy in (-1, 0, 1)), key=radius2)
        step /= 2
    # Leave antialiasing margin inside the conservative 64dp-diameter safe circle.
    scale = 312 / math.sqrt(radius2(center))
    crop = foreground.crop(box)
    crop = crop.resize((round(crop.width * scale), round(crop.height * scale)), Image.Resampling.LANCZOS)
    layer = Image.new('RGBA', (1080, 1080))
    layer.paste(crop, (round(540 + (box[0] - center[0]) * scale),
                       round(540 + (box[1] - center[1]) * scale)))
    return layer


def circle_mask(size, squircle=False):
    scale = 4
    mask = Image.new('L', (size * scale, size * scale))
    draw = ImageDraw.Draw(mask)
    box = (0, 0, size * scale - 1, size * scale - 1)
    if squircle:
        draw.rounded_rectangle(box, radius=size * scale * 0.24, fill=255)
    else:
        draw.ellipse(box, fill=255)
    return mask.resize((size, size), Image.Resampling.LANCZOS)


def preview(master, foreground, mono):
    image = Image.new('RGB', (1000, 650), '#eef2f7')
    draw = ImageDraw.Draw(image)
    font = ImageFont.load_default(size=16)
    draw.text((32, 22), 'Bitmapji', fill=INK, font=ImageFont.load_default(size=32))
    draw.text((32, 65), 'Emoji meets pixels - adaptive, legacy, and themed launcher icons', fill='#536277', font=font)
    display_alpha = mono.getchannel('A').crop((180, 180, 900, 900)).resize((160, 160), Image.Resampling.LANCZOS)
    for index, title in enumerate(['Circle', 'Squircle', 'Themed light', 'Themed dark', '108dp safe zone']):
        x, y, size = 32 + index * 194, 125, 160
        if index < 2:
            tile = master.resize((size, size), Image.Resampling.LANCZOS).convert('RGBA')
            tile.putalpha(circle_mask(size, squircle=index == 1))
        elif index < 4:
            light = index == 2
            tile = Image.new('RGBA', (size, size), '#d5efe7' if light else '#24483d')
            glyph = Image.new('RGBA', (size, size), '#214e40' if light else '#a5f0d4')
            glyph.putalpha(display_alpha)
            tile.alpha_composite(glyph)
            tile.putalpha(circle_mask(size))
        else:
            tile = Image.new('RGBA', (size, size), '#d8e0e9')
            td = ImageDraw.Draw(tile)
            for cy in range(0, size, 10):
                for cx in range(0, size, 10):
                    if (cx // 10 + cy // 10) % 2:
                        td.rectangle((cx, cy, cx + 9, cy + 9), fill='#f7f9fc')
            tile.alpha_composite(foreground.resize((size, size), Image.Resampling.LANCZOS))
            radius = size * 32 / 108
            td.ellipse((size / 2 - radius, size / 2 - radius, size / 2 + radius, size / 2 + radius), outline='#9567ba', width=1)
        image.paste(tile, (x, y), tile)
        draw.text((x, y + size + 14), title, fill=INK, font=font)
    draw.text((32, 357), 'Legacy icons at native pixel sizes (not enlarged)', fill=INK, font=font)
    for x, size in zip([32, 150, 292, 468, 690], [48, 72, 96, 144, 192]):
        image.paste(master.resize((size, size), Image.Resampling.LANCZOS), (x, 410))
        draw.text((x, 410 + size + 9), f'{size}px', fill=INK, font=font)
    return image


def outputs():
    source_path = HERE / 'generated-source.png'
    require(hashlib.sha256(source_path.read_bytes()).hexdigest() == SOURCE_SHA256, 'Generated source bytes changed')
    source = Image.open(source_path).convert('RGB')
    require(source.size == (1254, 1254), 'Unexpected source dimensions')
    foreground = fit(matte(source))
    red, green, _, alpha = foreground.split()
    marks = ImageChops.lighter(red, green).point([max(0, min(255, round((value - 50) * 255 / 120))) for value in range(256)])
    mono = Image.new('RGBA', foreground.size, 'white')
    mono.putalpha(ImageChops.multiply(alpha, marks))
    full = Image.new('RGBA', foreground.size, (*INK, 255))
    full.alpha_composite(foreground)
    # Android exposes the central 72dp of the 108dp adaptive layer.
    master = full.crop((180, 180, 900, 900)).convert('RGB').resize((1024, 1024), Image.Resampling.LANCZOS)
    images = {HERE / 'icon-master.png': master, HERE / 'preview.png': preview(master, foreground, mono)}
    for density, (legacy, adaptive) in DENSITIES.items():
        square = master.resize((legacy, legacy), Image.Resampling.LANCZOS)
        rounded = square.convert('RGBA')
        rounded.putalpha(circle_mask(legacy))
        images[RES / f'mipmap-{density}/ic_launcher.png'] = square
        images[RES / f'mipmap-{density}/ic_launcher_round.png'] = rounded
        images[RES / f'drawable-{density}/bitmapji_icon_foreground.png'] = foreground.resize((adaptive, adaptive), Image.Resampling.LANCZOS)
        images[RES / f'drawable-{density}/bitmapji_icon_monochrome.png'] = mono.resize((adaptive, adaptive), Image.Resampling.LANCZOS)
    return images


def validate(images):
    radii = {}
    for path, image in images.items():
        if path.name.startswith('bitmapji_icon_'):
            require(image.mode == 'RGBA', 'Adaptive layers need alpha')
            alpha = image.getchannel('A')
            points = envelope(alpha)
            radius = max(math.hypot(x - image.width / 2, y - image.height / 2) for x, y in points) * 108 / image.width
            require(radius <= 32.5, f'{path.name} exceeds safe zone: {radius}')
            require(alpha.getpixel((0, 0)) == 0, 'Adaptive corners must be transparent')
            coverage = sum(value >= 128 for value in alpha.getdata()) / (image.width * image.height)
            require(0.08 < coverage < 0.35, 'Unexpected adaptive foreground coverage')
            radii[str(path.relative_to(APP))] = round(radius, 4)
        elif path.name in ('ic_launcher.png', 'icon-master.png'):
            require(image.mode == 'RGB' and 'transparency' not in image.info, 'Legacy square/master must be opaque RGB')
        elif path.name == 'ic_launcher_round.png':
            require(image.mode == 'RGBA' and image.getpixel((0, 0))[3] == 0, 'Round icon corners must be transparent')
    # The monochrome treatment must cut out both eyes and the smile, not just silhouette the head.
    color_alpha = images[RES / 'drawable-xxxhdpi/bitmapji_icon_foreground.png'].getchannel('A')
    mono_alpha = images[RES / 'drawable-xxxhdpi/bitmapji_icon_monochrome.png'].getchannel('A')
    holes = sum(a >= 240 and b <= 16 for a, b in zip(color_alpha.getdata(), mono_alpha.getdata()))
    require(holes > 1500, 'Monochrome facial negative space is missing')
    for version in (26, 33):
        for name in ('ic_launcher', 'ic_launcher_round'):
            path = RES / f'mipmap-anydpi-v{version}/{name}.xml'
            root = ET.parse(path).getroot()
            require(root.tag == 'adaptive-icon', 'Invalid adaptive root')
            require([node.tag for node in root] == (['background', 'foreground'] if version == 26 else ['background', 'foreground', 'monochrome']), 'Wrong API-specific layers')
            for node in root:
                ref = node.attrib[ANDROID + 'drawable']
                require(ref.startswith('@drawable/'), 'Unexpected launcher reference')
                filename = ref.split('/')[1] + '.xml'
                candidates = list(RES.glob('drawable*/' + filename))
                require(len(candidates) == 1, f'Missing or shadowed launcher reference: {ref}')
                definition = ET.parse(candidates[0]).getroot()
                if definition.tag == 'bitmap':
                    require(definition.attrib.get(ANDROID + 'gravity') == 'fill', 'Adaptive layer must not receive a second inset')
                    asset = definition.attrib[ANDROID + 'src'].split('/')[1]
                    require(all(RES / f'drawable-{density}/{asset}.png' in images for density in DENSITIES), 'Missing raster density')
    return {'generatedImageCount': len(images), 'adaptiveAlphaRadiusDp': radii,
            'monochromeNegativeSpacePixels': holes, 'sourceSha256': SOURCE_SHA256}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--check', action='store_true', help='Compare regenerated bytes with checked-in assets; write nothing')
    args = parser.parse_args()
    images = outputs()
    report = validate(images)
    inventory = {}
    for path, image in sorted(images.items()):
        data = png(image)
        inventory[str(path.relative_to(APP))] = {'width': image.width, 'height': image.height,
                                                'mode': image.mode, 'sha256': hashlib.sha256(data).hexdigest()}
        if args.check:
            require(path.is_file() and path.read_bytes() == data, f'Asset needs regeneration: {path.relative_to(APP)}')
        else:
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_bytes(data)
    report['inventory'] = inventory
    if not args.check:
        target = APP / 'build/icon-check/asset-validation.json'
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_text(json.dumps(report, indent=2) + '\n')
    print(json.dumps(report, indent=2))


if __name__ == '__main__':
    main()
