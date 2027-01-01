#!/usr/bin/env python3
"""
Full Scrub & Rebrand Script for CTS Next.
Designed to run via GitHub Actions (.github/workflows/rebrand_cts_next.yml) or locally.

What it does:
  1. Renames Android applicationId, namespace, and Kotlin/Java packages:
       com.codingsenpi.ctsextended  -> <new_package> (default: com.ctsnext.app)
       com.akslabs.circletosearch   -> <new_package> (default: com.ctsnext.app)
  2. Physically relocates source directories (main / test / androidTest) to match <new_package>
     and removes empty legacy package folders.
  3. Updates LSPosed xposed_init, proguard-xposed.pro, proguard-rules.pro, AndroidManifest.xml,
     NativeContextualSearchHook.kt, broadcast actions, and FileProvider authorities to match.
  4. Scrubs every user-facing and internal reference to CTS-Extended / CTS Extended / AKS-Labs /
     codingsenpi (app_name, strings.xml, Kotlin/XML/Gradle/Workflows/README, drawable names).
  5. Updates repo URLs to the current GitHub repository (from GITHUB_REPOSITORY env var if set).
  6. Generates launcher icons + monochrome Material You icon + logo if assets/cts_next_icon.png exists.
  7. Runs a post-scrub verification audit so broken references are caught before committing.
"""

import argparse
import os
import re
import shutil
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent

OLD_PACKAGES = [
    "com.codingsenpi.ctsextended",
    "com.akslabs.circletosearch",
]

SKIP_DIRS = {
    ".git",
    ".github",
    ".gradle",
    ".idea",
    "build",
    "captures",
    ".cxx",
    "__pycache__",
}

# Files that must never be modified by the scrub script itself
SELF_PATHS = {
    "scripts/rebrand_cts_next.py",
    ".github/workflows/rebrand_cts_next.yml",
    "LICENSE",
}

TEXT_EXTENSIONS = {
    ".kt", ".java", ".xml", ".kts", ".gradle", ".pro", ".properties",
    ".md", ".txt", ".yml", ".yaml", ".json", ".sh", ".cfg",
}
TEXT_FILENAMES = {
    "xposed_init", "settings.gradle", "build.gradle", "proguard-rules.pro",
    "proguard-xposed.pro", "README", "README.md",
}


def is_text_file(path: Path) -> bool:
    if path.name in TEXT_FILENAMES:
        return True
    return path.suffix.lower() in TEXT_EXTENSIONS


def iter_repo_files(root: Path):
    for dirpath, dirnames, filenames in os.walk(root):
        dirnames[:] = [d for d in dirnames if d not in SKIP_DIRS]
        for fname in filenames:
            p = Path(dirpath) / fname
            rel = p.relative_to(root).as_posix()
            if rel in SELF_PATHS:
                continue
            yield p, rel


def validate_package_name(pkg: str) -> None:
    if not re.fullmatch(r"[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+", pkg):
        raise ValueError(
            f"Invalid Android package name '{pkg}'. Example: com.ctsnext.app"
        )


def relocate_source_trees(root: Path, new_pkg: str) -> int:
    """Move app/src/*/java/com/akslabs/circletosearch (and com/codingsenpi/ctsextended) -> new_pkg."""
    moved_files = 0
    new_parts = new_pkg.split(".")

    for src_set in ("main", "test", "androidTest", "debug", "release"):
        for lang in ("java", "kotlin"):
            base = root / "app" / "src" / src_set / lang
            if not base.exists():
                continue

            for old_pkg in OLD_PACKAGES:
                if old_pkg == new_pkg:
                    continue
                old_dir = base.joinpath(*old_pkg.split("."))
                if not old_dir.exists():
                    continue

                new_dir = base.joinpath(*new_parts)
                new_dir.mkdir(parents=True, exist_ok=True)

                for item in list(old_dir.rglob("*")):
                    if item.is_file():
                        rel_inside = item.relative_to(old_dir)
                        dest = new_dir / rel_inside
                        dest.parent.mkdir(parents=True, exist_ok=True)
                        shutil.move(str(item), str(dest))
                        moved_files += 1

                # Clean up empty directories left behind
                for sub in sorted(old_dir.rglob("*"), reverse=True):
                    if sub.is_dir():
                        try:
                            sub.rmdir()
                        except OSError:
                            pass
                cur = old_dir
                while cur != base and cur.exists():
                    try:
                        cur.rmdir()
                    except OSError:
                        break
                    cur = cur.parent

    if moved_files:
        print(f"[RELOCATED] Moved {moved_files} source files into {new_pkg.replace('.', '/')}")
    return moved_files


def rename_legacy_asset_files(root: Path) -> int:
    """Rename any resource/asset files containing cts_extended or circletosearch_extended."""
    renamed = 0
    res_dir = root / "app" / "src" / "main" / "res"
    if not res_dir.exists():
        return 0

    for p in sorted(res_dir.rglob("*")):
        if not p.is_file():
            continue
        new_name = p.name
        new_name = re.sub(r"cts_extended", "cts_next", new_name, flags=re.IGNORECASE)
        new_name = re.sub(r"ctsextended", "ctsnext", new_name, flags=re.IGNORECASE)
        if new_name != p.name:
            dest = p.with_name(new_name)
            if dest.exists():
                p.unlink()
            else:
                p.rename(dest)
            print(f"[RENAMED] {p.relative_to(root)} -> {dest.relative_to(root)}")
            renamed += 1
    return renamed


def scrub_text_files(root: Path, new_pkg: str, github_repo: str) -> int:
    changed_count = 0

    # Ordered replacements (most specific first)
    exact_replacements = [
        # Package names (applicationId, namespace, imports, manifest, xposed_init, proguard, hooks)
        ("com.codingsenpi.ctsextended", new_pkg),
        ("com.akslabs.circletosearch", new_pkg),
        # Repository URLs (if running in GitHub Actions or --repo provided)
        ("https://github.com/codingsenpi/CTS-Extended", f"https://github.com/{github_repo}" if github_repo else "https://github.com/CTS-Next/CTS-Next"),
        ("https://github.com/AKS-Labs/CircleToSearch", f"https://github.com/{github_repo}" if github_repo else "https://github.com/CTS-Next/CTS-Next"),
        ("https://github.com/sponsors/codingsenpi", f"https://github.com/{github_repo}" if github_repo else "https://github.com/CTS-Next/CTS-Next"),
        ("codingsenpi/CTS-Extended", github_repo if github_repo else "CTS-Next"),
        ("AKS-Labs/CircleToSearch", github_repo if github_repo else "CTS-Next"),
        # Brand & fork names
        ("Circle to Search Extended", "CTS Next"),
        ("CircleToSearch Extended", "CTS Next"),
        ("CTS-Extended", "CTS Next"),
        ("CTS Extended", "CTS Next"),
        ("CtsExtended", "CtsNext"),
        ("cts-extended", "cts-next"),
        ("cts_extended", "cts_next"),
        ("ctsextended", "ctsnext"),
        ("AKS-Labs", "CTS Next"),
        ("AKS Labs", "CTS Next"),
        ("codingsenpi", "ctsnext"),
    ]

    for path, rel in iter_repo_files(root):
        if not is_text_file(path):
            continue
        try:
            original = path.read_text(encoding="utf-8")
        except (UnicodeDecodeError, OSError):
            continue

        updated = original

        # 1. Apply ordered string replacements
        for old, new in exact_replacements:
            if old in updated:
                updated = updated.replace(old, new)

        # 2. Force app_name in all values*/strings.xml
        if path.name == "strings.xml" and "app/src/main/res/values" in rel:
            updated = re.sub(
                r'(<string\s+name="app_name"[^>]*>)([^<]*)(</string>)',
                r"\1CTS Next\3",
                updated,
            )

        # 3. Ensure rootProject.name in settings.gradle(.kts) is CTS-Next
        if path.name in ("settings.gradle.kts", "settings.gradle"):
            updated = re.sub(
                r'rootProject\.name\s*=\s*["\'][^"\']+["\']',
                'rootProject.name = "CTS-Next"',
                updated,
            )

        # 4. Ensure applicationId & namespace in app/build.gradle(.kts) match new_pkg
        if rel in ("app/build.gradle.kts", "app/build.gradle"):
            updated = re.sub(
                r'(namespace\s*=\s*["\'])([^"\']+)(["\'])',
                rf"\g<1>{new_pkg}\g<3>",
                updated,
            )
            updated = re.sub(
                r'(applicationId\s*=\s*["\'])([^"\']+)(["\'])',
                rf"\g<1>{new_pkg}\g<3>",
                updated,
            )
            updated = re.sub(
                r'(applicationId\s+["\'])([^"\']+)(["\'])',
                rf"\g<1>{new_pkg}\g<3>",
                updated,
            )

        # 5. Clean up any remaining case-insensitive "CTS-Extended" / "CTS Extended"
        updated = re.sub(r"cts[-_\s]+extended", "CTS Next", updated, flags=re.IGNORECASE)

        if updated != original:
            path.write_text(updated, encoding="utf-8")
            print(f"[SCRUBBED] {rel}")
            changed_count += 1

    return changed_count


def generate_icons_if_present(root: Path) -> int:
    icon_src = root / "assets" / "cts_next_icon.png"
    if not icon_src.exists():
        print("[INFO] assets/cts_next_icon.png not found — skipping icon generation.")
        return 0

    try:
        from PIL import Image, ImageOps
    except ImportError:
        print("[WARN] Pillow not installed — skipping icon generation.")
        return 0

    im = Image.open(icon_src).convert("RGBA")
    changed = 0

    drawable_dir = root / "app" / "src" / "main" / "res" / "drawable"
    drawable_dir.mkdir(parents=True, exist_ok=True)
    logo_out = drawable_dir / "cts_next_logo.png"
    im.resize((512, 512), Image.Resampling.LANCZOS).save(logo_out, "PNG")
    print(f"[ICON] {logo_out.relative_to(root)}")
    changed += 1

    mipmap_sizes = {
        "mipmap-mdpi": 48,
        "mipmap-hdpi": 72,
        "mipmap-xhdpi": 96,
        "mipmap-xxhdpi": 144,
        "mipmap-xxxhdpi": 192,
    }
    res_dir = root / "app" / "src" / "main" / "res"
    for folder, size in mipmap_sizes.items():
        mdir = res_dir / folder
        if not mdir.exists():
            continue
        resized = im.resize((size, size), Image.Resampling.LANCZOS)
        for fname in ("ic_launcher.png", "ic_launcher_round.png", "ic_launcher_foreground.png"):
            out_path = mdir / fname
            if out_path.exists():
                resized.save(out_path, "PNG")
                print(f"[ICON] {out_path.relative_to(root)}")
                changed += 1

    # Material You monochrome themed icon (Android 13+)
    mono = ImageOps.grayscale(im.convert("RGB")).resize((432, 432), Image.Resampling.LANCZOS)
    mono_rgba = Image.new("RGBA", (432, 432), (255, 255, 255, 0))
    mono_rgba.putalpha(mono)
    mono_out = drawable_dir / "ic_launcher_monochrome.png"
    mono_rgba.save(mono_out, "PNG")
    print(f"[ICON] {mono_out.relative_to(root)}")
    changed += 1

    return changed


def verify_scrub(root: Path, new_pkg: str) -> None:
    print("\n=== Post-Scrub Verification Audit ===")
    leftover_pat = re.compile(
        r"com\.akslabs\.circletosearch|com\.codingsenpi\.ctsextended|cts[-_\s]+extended|codingsenpi|aks[-_\s]?labs",
        re.IGNORECASE,
    )
    leftovers = []
    for path, rel in iter_repo_files(root):
        if not is_text_file(path):
            continue
        try:
            text = path.read_text(encoding="utf-8")
        except (UnicodeDecodeError, OSError):
            continue
        for idx, line in enumerate(text.splitlines(), 1):
            if leftover_pat.search(line):
                leftovers.append(f"  {rel}:{idx}: {line.strip()[:120]}")

    if leftovers:
        print(f"[WARN] Found {len(leftovers)} leftover reference(s):")
        for item in leftovers[:25]:
            print(item)
    else:
        print("[OK] Zero leftover references to extended / akslabs / codingsenpi!")

    # Verify xposed_init points to an existing hook file in the new package
    xposed_init = root / "app" / "src" / "main" / "assets" / "xposed_init"
    if xposed_init.exists():
        entry = xposed_init.read_text(encoding="utf-8").strip().splitlines()[0].strip()
        expected_kt = root / "app" / "src" / "main" / "java" / (entry.replace(".", "/") + ".kt")
        if expected_kt.exists():
            print(f"[OK] xposed_init -> {entry} (file exists)")
        else:
            print(f"[ERROR] xposed_init points to {entry}, but {expected_kt.relative_to(root)} not found!")
            sys.exit(1)

    # Verify build.gradle(.kts) has the new package
    for gradle_rel in ("app/build.gradle.kts", "app/build.gradle"):
        gp = root / gradle_rel
        if gp.exists():
            gtxt = gp.read_text(encoding="utf-8")
            if new_pkg in gtxt:
                print(f"[OK] {gradle_rel} uses {new_pkg}")
            else:
                print(f"[ERROR] {gradle_rel} does not contain {new_pkg}!")
                sys.exit(1)


def main() -> None:
    parser = argparse.ArgumentParser(description="Full scrub & rebrand to CTS Next")
    parser.add_argument(
        "--package",
        default=os.environ.get("CTS_NEXT_PACKAGE", "com.ctsnext.app"),
        help="New Android package name / applicationId (default: com.ctsnext.app)",
    )
    parser.add_argument(
        "--repo",
        default=os.environ.get("GITHUB_REPOSITORY", ""),
        help="GitHub owner/repo for README links (auto-detected in GitHub Actions)",
    )
    args = parser.parse_args()

    new_pkg = args.package.strip()
    validate_package_name(new_pkg)

    print(f"Starting full scrub -> CTS Next (package: {new_pkg})")
    relocate_source_trees(ROOT, new_pkg)
    rename_legacy_asset_files(ROOT)
    scrubbed = scrub_text_files(ROOT, new_pkg, args.repo.strip())
    icons = generate_icons_if_present(ROOT)
    verify_scrub(ROOT, new_pkg)
    print(f"\nDone! Scrubbed {scrubbed} text files, generated {icons} icon assets.")


if __name__ == "__main__":
    main()
