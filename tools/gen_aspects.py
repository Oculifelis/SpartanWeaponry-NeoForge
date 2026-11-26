"""Writes the Thaumaturge aspect data map for every item the mod registers. Run from the repo root:
    python tools/gen_aspects.py
The item list is read from ModItems.java, so the map always matches the registry. Each entry only applies when
Thaumaturge is loaded. Metal and gem weapons get their material aspect by ingot count, taken from the iron recipe
of the same weapon type."""
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
MOD = "spartan_weaponry_unofficial"
SRC = ROOT / "src/main/java/org/xiyu/spartanweaponryunofficial/init/ModItems.java"
RECIPE_DIRS = [d for d in ROOT.glob(f"src/*/resources/data/{MOD}/recipe") if d.is_dir()]
OUT = ROOT / "src/main/resources/data/thaumaturge/data_maps/item/base_aspects.json"

MATERIALS = ["wooden", "stone", "copper", "iron", "golden", "diamond", "netherite", "tin", "bronze", "steel", "silver",
             "electrum", "lead", "nickel", "invar", "constantan", "platinum", "aluminum"]
RANGED_MATERIALS = ["wooden", "leather"] + MATERIALS[2:]
STRENGTHENED = ("longbow", "heavy_crossbow")
THROWN = ("throwing_knife", "tomahawk", "javelin", "boomerang")
# Material aspects, as (aspect, per ingot). Mod metals have no aspects of their own in Thaumaturge.
MATERIAL = {
    "wooden": [("herba", 5)], "stone": [("terra", 5)], "leather": [("bestia", 5), ("praemunio", 5)],
    "diamond": [("vitreus", 10)], "netherite": [("metallum", 10), ("ignis", 5)], "golden": [("metallum", 10), ("desiderium", 3)],
}
WEAPON = {"longbow": [("aversio", 5), ("instrumentum", 5)], "heavy_crossbow": [("aversio", 5), ("machina", 5)]}


def src_names():
    """Every item path the registry creates: single registerItem calls plus the per-material weapon families."""
    text = SRC.read_text(encoding="utf-8")
    singles = re.findall(r'REGISTRY\.registerItem\("([a-z_]+)"', text)
    families = re.findall(r'new (WeaponItems(?:Melee|Ranged|Throwing))\(REGISTRY, "([a-z_]+)"', text)
    return singles, families


def family_items(kind, name):
    out = []
    if kind == "WeaponItemsMelee":
        for m in MATERIALS:
            out.append((m, f"{name}_wooden" if m == "wooden" else f"{'golden' if m == 'golden' else m}_{name}"))
    elif kind == "WeaponItemsRanged":
        suffix = "_strengthened" if name in STRENGTHENED else ""
        for m in RANGED_MATERIALS:
            out.append((m, f"{name}_{m}{suffix}"))
    else:
        for m in MATERIALS:
            out.append((m, f"{name}_{m}"))
    return out


def ingot_count(name):
    for cand in (f"iron_{name}", f"{name}_iron", f"{name}_iron_strengthened"):
        p = next((d / f"{cand}.json" for d in RECIPE_DIRS if (d / f"{cand}.json").exists()), None)
        if p:
            r = json.loads(p.read_text(encoding="utf-8"))
            keys = [k for k, v in r["key"].items() if v == "#c:ingots/iron"]
            return max(1, sum(row.count(k) for row in r["pattern"] for k in keys))
    return 1


def weapon(name, mat, count):
    out = []
    for a, per in MATERIAL.get(mat, [("metallum", 10)]):
        out.append((a, min(40, per * count)))
    out += WEAPON.get(name, [("aversio", 5)] + ([("volatus", 3)] if name in THROWN else []))
    out.append(("herba", 1))
    return out


SPECIAL = {
    "simple_handle": [("herba", 2), ("fabrico", 1)], "handle": [("herba", 3), ("fabrico", 1), ("bestia", 1)],
    "simple_pole": [("herba", 3)], "pole": [("herba", 5), ("fabrico", 1)],
    "explosive_charge": [("ignis", 10), ("perditio", 10), ("alkimia", 5)],
    "dynamite": [("ignis", 10), ("perditio", 10), ("alkimia", 5)],
    "wooden_club": [("herba", 10), ("aversio", 5)],
    "studded_club": [("herba", 10), ("metallum", 5), ("aversio", 5)],
    "cestus": [("bestia", 10), ("praemunio", 5), ("aversio", 5)],
    "studded_cestus": [("bestia", 10), ("praemunio", 5), ("metallum", 5), ("aversio", 5)],
    "weapon_oil": [("aqua", 5), ("alkimia", 10), ("praecantatio", 5)],
    "quiver_compartment": [("vacuos", 10), ("praemunio", 5)],
    "medium_quiver_brace": [("praemunio", 5), ("metallum", 5)], "large_quiver_brace": [("praemunio", 5), ("metallum", 10)],
    "huge_quiver_brace": [("praemunio", 5), ("metallum", 15)],
    "explosive_arrow": [("aversio", 5), ("ignis", 5), ("perditio", 5)],
    "spectral_bolt": [("aversio", 5), ("sensus", 10), ("praecantatio", 5)],
}
HEADS = {
    "blaze_head": [("ignis", 10), ("spiritus", 5)], "enderman_head": [("alienis", 10), ("spiritus", 5)],
    "spider_head": [("bestia", 10), ("spiritus", 5)], "cave_spider_head": [("bestia", 10), ("venenum", 0)],
    "zombified_piglin_head": [("exanimis", 10), ("ignis", 5)], "husk_head": [("exanimis", 10), ("terra", 5)],
    "stray_skull": [("exanimis", 10), ("gelum", 5)], "drowned_head": [("exanimis", 10), ("aqua", 5)],
    "illager_head": [("humanus", 10), ("alienis", 5)], "witch_head": [("humanus", 10), ("praecantatio", 5)],
}
HEADS["cave_spider_head"] = [("bestia", 10), ("vitium", 5)]
for k, v in HEADS.items():
    SPECIAL[k] = [("mortuus", 10), ("spiritus", 10)] + [x for x in v if x[0] != "spiritus"]
ARROW_MAT = {"wooden": [("herba", 3)], "copper": [("metallum", 3)], "iron": [("metallum", 3)],
             "diamond": [("vitreus", 3)], "netherite": [("metallum", 5), ("ignis", 3)]}
for kind, base in (("arrow", [("aversio", 5)]), ("bolt", [("aversio", 5), ("machina", 1)])):
    mats = ["wooden", "copper", "iron", "diamond", "netherite"] if kind == "arrow" else ["", "copper", "diamond", "netherite"]
    for m in mats:
        name = f"{m}_{kind}" if m else kind
        SPECIAL[name] = base + ARROW_MAT.get(m, [("metallum", 3)])
        SPECIAL[f"tipped_{name}"] = SPECIAL[name] + [("praecantatio", 5)]
for size, n in (("small", 5), ("medium", 10), ("large", 15), ("huge", 20)):
    for kind in ("arrow", "bolt"):
        SPECIAL[f"{size}_{kind}_quiver"] = [("bestia", n), ("praemunio", 5), ("vacuos", n)]


def entry(item, vals):
    return {"neoforge:conditions": [{"type": "neoforge:mod_loaded", "modid": "thaumaturge"},
                                    {"type": "neoforge:registered", "value": f"{MOD}:{item}"}],
            "value": [{"aspect": f"thaumaturge:{a}", "amount": n} for a, n in vals if n > 0]}


def main():
    singles, families = src_names()
    values = {}
    for name in singles:
        if name not in SPECIAL:
            raise SystemExit(f"no aspects chosen for {name}")
        values[f"{MOD}:{name}"] = entry(name, SPECIAL[name])
    for kind, name in families:
        count = ingot_count(name)
        for mat, item in family_items(kind, name):
            values[f"{MOD}:{item}"] = entry(item, weapon(name, mat, count))
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text(json.dumps({"values": values}, indent=2) + "\n", encoding="utf-8")
    print(f"{len(values)} items ({len(singles)} single, {sum(1 for _ in families)} weapon families)")


if __name__ == "__main__":
    main()
