#!/usr/bin/env python3
"""Fail if a Timnor locale is missing a resource or changes its format contract."""
from collections import Counter
from pathlib import Path
import re
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
CATALOGS = (
    ROOT / "shared/src/commonMain/composeResources",
    ROOT / "app/src/main/res",
)
FORMAT = re.compile(r"%(?:(\d+)\$)?(?:\.\d+)?([dsf@])")
CYRILLIC = re.compile(r"[А-Яа-яЁё]")
CHECKS = 0


def check(condition, label):
    global CHECKS
    CHECKS += 1
    if not condition:
        raise AssertionError(label)


def signature(text):
    return Counter((int(index) if index else pos, kind)
                   for pos, (index, kind) in enumerate(FORMAT.findall(text or ""), 1))


def catalog(path):
    elements = list(ET.parse(path).getroot())
    entries = {(node.tag, node.attrib["name"]): node for node in elements}
    check(len(elements) == len(entries), f"Duplicate key: {path}")
    return entries


def validate(base, translated, locale):
    check(base.keys() == translated.keys(), f"{locale}: missing/extra {base.keys() ^ translated.keys()}")
    for key, source in base.items():
        target = translated[key]
        if source.tag == "string":
            check(bool(target.text and target.text.strip()), f"{locale}: empty {key}")
            check(signature(source.text) == signature(target.text), f"{locale}: wrong placeholders {key}")
        elif source.tag == "string-array":
            check(len(source) == len(target), f"{locale}: array length {key}")
            for left, right in zip(source, target):
                check(bool(right.text and right.text.strip()), f"{locale}: empty array item {key}")
                check(signature(left.text) == signature(right.text), f"{locale}: array format {key}")
        elif source.tag == "plurals":
            by_quantity = {item.attrib["quantity"]: item for item in target}
            expected = {"one", "few", "many", "other"} if locale == "ru" else {"one", "other"}
            check(set(by_quantity) == expected, f"{locale}: plural forms {key}")
            for item in by_quantity.values():
                check(signature(item.text) == signature(source.find("item[@quantity='other']").text),
                      f"{locale}: plural format {key}")


def ios_catalog(locale):
    path = ROOT / f"iosApp/{locale}.lproj/Localizable.strings"
    pairs = re.findall(r'^"([^"]+)"\s*=\s*"([^"]*)";\s*$', path.read_text(), re.M)
    entries = dict(pairs)
    check(len(entries) == len(pairs) == len(path.read_text().splitlines()), f"{locale}: invalid iOS catalog")
    return entries


def main():
    for directory in CATALOGS:
        base_path = directory / "values/strings.xml"
        base = catalog(base_path)
        check(base_path.read_bytes() == (directory / "values-nb/strings.xml").read_bytes(),
              f"Norwegian Bokmål explicit catalog differs from default: {directory}")
        for locale in ("en", "ru"):
            translated = catalog(directory / f"values-{locale}/strings.xml")
            validate(base, translated, locale)
        # Brands, punctuation, literal currency and placeholders may match across locales.
        # Russian must otherwise use Cyrillic, including all count forms and calendar labels.
        russian = catalog(directory / "values-ru/strings.xml")
        for key, node in russian.items():
            value = "".join(node.itertext()).strip()
            remaining = FORMAT.sub("", value)
            remaining = re.sub(r"Timnor|Plannor|NOK|ru_RU|\\u00A0", "", remaining)
            check(not re.search(r"[a-zA-Z]", remaining) or CYRILLIC.search(remaining),
                  f"Untranslated Russian text: {key}")
        print(f"{directory.relative_to(ROOT)}: {len(base)} entries × 3 locales")
    # Ensure resource references resolve. R includes Android framework resources, so check only
    # generated Compose string, plural and array accesses here.
    shared_base = catalog(CATALOGS[0] / "values/strings.xml")
    references = set()
    for source in (ROOT / "shared/src").rglob("*.kt"):
        if "Test" in source.parts or "Test" in source.name:
            continue
        references.update(re.findall(r"\bRes\.(string|plurals|array)\.([a-zA-Z0-9_]+)", source.read_text()))
    for kind, key in sorted(references):
        check(({"array": "string-array"}.get(kind, kind), key) in shared_base,
              f"Shared resource reference missing: {kind}.{key}")
    base = ios_catalog("nb")
    for locale in ("en", "ru"):
        target = ios_catalog(locale)
        check(target.keys() == base.keys(), f"{locale}: native keys")
        for key, value in base.items():
            check(bool(target[key]), f"{locale}: empty {key}")
            check(signature(value) == signature(target[key]), f"{locale}: native format {key}")
    config = ET.parse(ROOT / "app/src/main/res/xml/locales_config.xml").getroot()
    check({item.attrib["{http://schemas.android.com/apk/res/android}name"] for item in config} == {"nb", "en", "ru"}, "Android supported languages")
    pbx = (ROOT / "iosApp/Timnor.xcodeproj/project.pbxproj").read_text()
    for locale in ("en", "nb", "ru"):
        check(f"{locale}.lproj/Localizable.strings" in pbx, f"iOS resource registered: {locale}")
    print(f"iOS: {len(base)} entries × 3 locales")
    print(f"PASS: {CHECKS} checks")


if __name__ == "__main__":
    main()
