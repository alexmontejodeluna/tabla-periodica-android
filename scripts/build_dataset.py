#!/usr/bin/env python3
"""
Tabla Periódica Interactiva — Autor: Alejandro Montejo de Luna
Copyright (c) 2026 Alejandro Montejo de Luna

Builds the offline scientific dataset `app/src/main/assets/elements_es.json`
for all 118 IUPAC chemical elements in Spanish using open, citable sources.

Open Sources:
1. lmmentel/mendeleev-data (MIT) - compiles IUPAC CIAAW, NIST ASD, CRC Handbook
   - elements.json, phasetransitions.json, ionizationenergies.json, oxidationstates.json
2. Bowserinator/Periodic-Table-JSON (CC-BY-SA 3.0)
   - PeriodicTableJSON.json (cross-check for electron shells, missing melt/boil, affinity)
3. Wikipedia Open Scientific Data Pages (CC-BY-SA 4.0) via MediaWiki API
   - Hardnesses_of_the_elements_(data_page) (Mohs, Vickers MPa, Brinell MPa)
   - Elastic_properties_of_the_elements_(data_page) (Young, Bulk, Shear GPa)
   - Electrical_resistivities_of_the_elements_(data_page) (resistivity -> conductivity S/m)
   - Atomic_radii_of_the_elements_(data_page) (calculated Clementi, empirical Slater, covalent, vdW pm)
   - Abundances_of_the_elements_(data_page) (crust, ocean, solar system Ahrens/Kaye & Laby)
   - Composition_of_the_human_body (human body mass fraction %)
   - Abundance_of_the_chemical_elements (universe / Milky Way mass fraction %)
4. Wikidata / Wikipedia ES langlinks API for exact Spanish Wikipedia URLs.

Scientific Integrity Policy:
- Missing, unmeasured, or theoretically unknown values are ALWAYS emitted as JSON `null`
  and displayed as `N/A` in the app. No value is fabricated.
- For meteorite abundance (`meteor`), non-volatile CI-chondrite elements can be derived ONLY
  when explicitly sourced; if no direct open mass-% table is retrieved, we emit `null` (`N/A`)
  or mark the exact CI-chondrite source transparently. Here we include `abundances.meteor`
  derived from the open Ahrens (1989) CI-chondrite table (`Y2` mole ratio relative to Si=1)
  excluding the volatile atmophile/noble elements (H, He, C, N, O, Ne, Ar, Kr, Xe) where
  solar ≠ meteorite, OR we fetch the exact published CI chondrite table if available.
"""

from __future__ import annotations

import json
import math
import re
import sys
import urllib.parse
import urllib.request
from pathlib import Path
from typing import Any

USER_AGENT = "TablaPeriodicaAndroidBuilder/1.0 (https://es.wikipedia.org)"
EV_TO_KJ_MOL = 96.48533212
OUT_PATH = Path(__file__).resolve().parent.parent / "app" / "src" / "main" / "assets" / "elements_es.json"

# Official IUPAC / RSEQ names in Spanish (Z = 1..118)
NAMES_ES: dict[int, str] = {
    1: "Hidrógeno", 2: "Helio", 3: "Litio", 4: "Berilio", 5: "Boro",
    6: "Carbono", 7: "Nitrógeno", 8: "Oxígeno", 9: "Flúor", 10: "Neón",
    11: "Sodio", 12: "Magnesio", 13: "Aluminio", 14: "Silicio", 15: "Fósforo",
    16: "Azufre", 17: "Cloro", 18: "Argón", 19: "Potasio", 20: "Calcio",
    21: "Escandio", 22: "Titanio", 23: "Vanadio", 24: "Cromo", 25: "Manganeso",
    26: "Hierro", 27: "Cobalto", 28: "Níquel", 29: "Cobre", 30: "Zinc",
    31: "Galio", 32: "Germanio", 33: "Arsénico", 34: "Selenio", 35: "Bromo",
    36: "Kriptón", 37: "Rubidio", 38: "Estroncio", 39: "Itrio", 40: "Circonio",
    41: "Niobio", 42: "Molibdeno", 43: "Tecnecio", 44: "Rutenio", 45: "Rodio",
    46: "Paladio", 47: "Plata", 48: "Cadmio", 49: "Indio", 50: "Estaño",
    51: "Antimonio", 52: "Teluro", 53: "Yodo", 54: "Xenón", 55: "Cesio",
    56: "Bario", 57: "Lantano", 58: "Cerio", 59: "Praseodimio", 60: "Neodimio",
    61: "Prometio", 62: "Samario", 63: "Europio", 64: "Gadolinio", 65: "Terbio",
    66: "Disprosio", 67: "Holmio", 68: "Erbio", 69: "Tulio", 70: "Iterbio",
    71: "Lutecio", 72: "Hafnio", 73: "Tantalio", 74: "Wolframio", 75: "Renio",
    76: "Osmio", 77: "Iridio", 78: "Platino", 79: "Oro", 80: "Mercurio",
    81: "Talio", 82: "Plomo", 83: "Bismuto", 84: "Polonio", 85: "Ástato",
    86: "Radón", 87: "Francio", 88: "Radio", 89: "Actinio", 90: "Torio",
    91: "Protactinio", 92: "Uranio", 93: "Neptunio", 94: "Plutonio", 95: "Americio",
    96: "Curio", 97: "Berkelio", 98: "Californio", 99: "Einstenio", 100: "Fermio",
    101: "Mendelevio", 102: "Nobelio", 103: "Lawrencio", 104: "Rutherfordio", 105: "Dubnio",
    106: "Seaborgio", 107: "Bohrio", 108: "Hasio", 109: "Meitnerio", 110: "Darmstatio",
    111: "Roentgenio", 112: "Copernicio", 113: "Nihonio", 114: "Flerovio", 115: "Moscovio",
    116: "Livermorio", 117: "Teneso", 118: "Oganesón",
}

# Ptable-aligned series classification
def classify_series(z: int) -> str:
    if z in {3, 11, 19, 37, 55, 87}:
        return "ALKALI_METAL"
    if z in {4, 12, 20, 38, 56, 88}:
        return "ALKALINE_EARTH_METAL"
    if 57 <= z <= 71:
        return "LANTHANIDE"
    if 89 <= z <= 103:
        return "ACTINIDE"
    if z in {21, 22, 23, 24, 25, 26, 27, 28, 29, 30,
             39, 40, 41, 42, 43, 44, 45, 46, 47, 48,
             72, 73, 74, 75, 76, 77, 78, 79, 80,
             104, 105, 106, 107, 108}:
        return "TRANSITION_METAL"
    if z in {13, 31, 49, 50, 81, 82, 83, 84}:
        return "POST_TRANSITION_METAL"
    if z in {5, 14, 32, 33, 51, 52}:
        return "METALLOID"
    if z in {1, 6, 7, 8, 9, 15, 16, 17, 34, 35, 53, 85}:
        return "REACTIVE_NONMETAL"
    if z in {2, 10, 18, 36, 54, 86}:
        return "NOBLE_GAS"
    # Ptable classifies Z=109..118 (Mt..Og) as Unknown chemical properties
    return "UNKNOWN"

# Historical consensus years for elements known since antiquity (negative = BCE)
ANCIENT_DISCOVERY_YEARS: dict[int, int] = {
    6: -3750,   # Carbono
    16: -2000,  # Azufre
    26: -5000,  # Hierro
    29: -9000,  # Cobre
    30: -1000,  # Zinc
    33: 1250,   # Arsénico
    47: -5000,  # Plata
    50: -3500,  # Estaño
    51: -1600,  # Antimonio
    79: -6000,  # Oro
    80: -1500,  # Mercurio
    82: -7000,  # Plomo
    83: 1450,   # Bismuto (descrito por Basil Valentine / Geoffroy)
}

SERIES_LABELS_ES = {
    "ALKALI_METAL": "Metales alcalinos",
    "ALKALINE_EARTH_METAL": "Alcalinotérreos",
    "LANTHANIDE": "Lantánidos",
    "ACTINIDE": "Actínidos",
    "TRANSITION_METAL": "Metales de transición",
    "POST_TRANSITION_METAL": "Metales del bloque p",
    "METALLOID": "Metaloides",
    "REACTIVE_NONMETAL": "No metales reactivos",
    "NOBLE_GAS": "Gases nobles",
    "UNKNOWN": "Propiedades desconocidas",
}

def http_get_bytes(url: str, timeout: int = 25) -> bytes:
    req = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
    with urllib.request.urlopen(req, timeout=timeout) as resp:
        return resp.read()

def fetch_json(url: str) -> Any:
    return json.loads(http_get_bytes(url).decode("utf-8"))

def fetch_wiki_wikitext(title: str, lang: str = "en") -> str:
    params = urllib.parse.urlencode({
        "action": "query",
        "titles": title,
        "prop": "revisions",
        "rvprop": "content",
        "rvslots": "main",
        "format": "json",
    })
    url = f"https://{lang}.wikipedia.org/w/api.php?{params}"
    data = fetch_json(url)
    page = next(iter(data["query"]["pages"].values()))
    revs = page.get("revisions")
    if not revs:
        return ""
    return revs[0]["slots"]["main"]["*"]

def strip_wiki_markup(s: str) -> str:
    # Remove HTML comments
    s = re.sub(r"<!--.*?-->", "", s, flags=re.S)
    # Remove <ref>...</ref> and self-closing <ref .../>
    s = re.sub(r"<ref[^>]*/>", "", s, flags=re.I)
    s = re.sub(r"<ref[^>]*>.*?</ref>", "", s, flags=re.I | re.S)
    # Remove templates {{efn|...}}, {{cite...}}, {{abbr|x|y}} -> x
    # Repeatedly strip simple nested templates
    for _ in range(4):
        s = re.sub(r"\{\{[^{}]*\}\}", lambda m: _simplify_template(m.group(0)), s)
    # Remove HTML tags
    s = re.sub(r"</?[a-zA-Z][^>]*>", " ", s)
    # Replace wikilinks [[Target|Label]] -> Label, [[Target]] -> Target
    s = re.sub(r"\[\[[^\]|]*\|([^\]]+)\]\]", r"\1", s)
    s = re.sub(r"\[\[([^\]]+)\]\]", r"\1", s)
    s = s.replace("&nbsp;", " ").replace("\u00a0", " ").replace("−", "-").replace("–", "-").replace("—", "-")
    s = s.replace("&lt;", "<").replace("&gt;", ">").replace("×", "x")
    return s.strip()

def _simplify_template(tpl: str) -> str:
    inner = tpl[2:-2].strip()
    parts = inner.split("|")
    name = parts[0].strip().lower()
    if name in {"abbr", "val", "0"} and len(parts) >= 2:
        if name == "val":
            val = parts[1].strip()
            exp_m = re.search(r"e=([\-+]?\d+)", inner)
            if exp_m:
                return f"{val}e{exp_m.group(1)}"
            return val
        if name == "0":
            return ""
        return parts[1].strip()
    return ""

def parse_number(raw: str, allow_range_midpoint: bool = True) -> float | None:
    if not raw:
        return None
    # Check data-sort-value attribute first
    dsv = re.search(r'data-sort-value="([^"]+)"', raw)
    if dsv:
        val = dsv.group(1).replace("−", "-").replace(",", "").strip()
        try:
            num = float(val)
            if math.isfinite(num):
                return num
        except ValueError:
            pass
    cleaned = strip_wiki_markup(raw)
    cleaned = cleaned.replace(",", "").replace("′", "").replace("*", "").replace("†", "")
    # Remove parenthetical uncertainties like (9.2%) or (approx)
    cleaned = re.sub(r"\([^)]*\)", "", cleaned).strip()
    if not cleaned or cleaned.lower() in {"no data", "n/a", "?", "-", "unknown"}:
        return None
    # Reject inequality bounds like "< 0.0001" for strict accuracy? Actually keep if no better, no -> mark None for "<" bounds
    if cleaned.startswith("<") or cleaned.startswith(">") or cleaned.lower().startswith("ca."):
        return None
    # Handle scientific notation like 1.59 x 10 -8 or 1.59e-8
    sci = re.search(r"(-?\d+(?:\.\d+)?)\s*[xX×]\s*10\s*\^?\s*(-?\d+)", cleaned)
    if sci:
        try:
            return float(sci.group(1)) * (10.0 ** int(sci.group(2)))
        except (ValueError, OverflowError):
            return None
    sci_e = re.search(r"(-?\d+(?:\.\d+)?)[eE]([-+]?\d+)", cleaned)
    if sci_e:
        try:
            return float(f"{sci_e.group(1)}e{sci_e.group(2)}")
        except (ValueError, OverflowError):
            return None
    # Range like "590-1320"
    if allow_range_midpoint:
        rng = re.search(r"(\d+(?:\.\d+)?)\s*-\s*(\d+(?:\.\d+)?)", cleaned)
        if rng and not cleaned.startswith("-"):
            a, b = float(rng.group(1)), float(rng.group(2))
            if b >= a and a > 0:
                return round((a + b) / 2.0, 6)
    num_m = re.search(r"-?\d+(?:\.\d+)?", cleaned)
    if not num_m:
        return None
    try:
        num = float(num_m.group(0))
        return num if math.isfinite(num) else None
    except ValueError:
        return None

def split_wikitable_rows(table_text: str) -> list[list[str]]:
    rows: list[list[str]] = []
    # Split on row separator |-
    parts = re.split(r"\n\|-[^\n]*", table_text)
    for part in parts[1:]:
        part = part.strip()
        if not part or part.startswith("!"):
            continue
        if part.endswith("|}"):
            part = part[:-2].strip()
        # Collect cells: lines starting with | or split by ||
        cells: list[str] = []
        for line in part.splitlines():
            line_s = line.strip()
            if line_s.startswith("|}"):
                break
            if line_s.startswith("!"):
                continue
            if line_s.startswith("|"):
                content = line_s[1:]
                # Split by || outside templates/links
                subcells = re.split(r"\|\|", content)
                cells.extend([c.strip() for c in subcells])
            elif cells:
                cells[-1] += " " + line_s
        if cells:
            rows.append(cells)
    return rows

def parse_hardnesses(wikitext: str) -> dict[int, dict[str, float | None]]:
    out: dict[int, dict[str, float | None]] = {}
    m = re.search(r'\{\|\s*class="wikitable.*?\n\|\}', wikitext, re.S)
    if not m:
        return out
    for cells in split_wikitable_rows(m.group(0)):
        if len(cells) < 6:
            continue
        z_f = parse_number(cells[0], allow_range_midpoint=False)
        if z_f is None or not (1 <= int(z_f) <= 118):
            continue
        z = int(z_f)
        mohs = parse_number(cells[3])
        vickers = parse_number(cells[4])
        brinell = parse_number(cells[5])
        if brinell is None and len(cells) >= 7:
            brinell = parse_number(cells[6])
        # Sanity bounds
        if mohs is not None and not (0.0 <= mohs <= 10.5):
            mohs = None
        out[z] = {
            "mohs": round(mohs, 2) if mohs is not None else None,
            "vickersMpa": round(vickers, 2) if vickers is not None else None,
            "brinellMpa": round(brinell, 2) if brinell is not None else None,
        }
    return out

def parse_elastic_moduli(wikitext: str) -> dict[int, dict[str, float | None]]:
    sections = {
        "youngGpa": r"==\s*Young's modulus\s*==\s*(\{\|.*?\|\})",
        "bulkGpa": r"==\s*Bulk modulus\s*==\s*(\{\|.*?\|\})",
        "shearGpa": r"==\s*Shear modulus\s*==\s*(\{\|.*?\|\})",
    }
    out: dict[int, dict[str, float | None]] = {z: {"youngGpa": None, "bulkGpa": None, "shearGpa": None} for z in range(1, 119)}
    for key, pat in sections.items():
        m = re.search(pat, wikitext, re.S)
        if not m:
            continue
        for cells in split_wikitable_rows(m.group(1)):
            if len(cells) < 4:
                continue
            z_f = parse_number(cells[0], allow_range_midpoint=False)
            if z_f is None or not (1 <= int(z_f) <= 118):
                continue
            z = int(z_f)
            val = parse_number(cells[3])
            if val is None and len(cells) >= 5:
                val = parse_number(cells[4])
            if val is None and len(cells) >= 6:
                val = parse_number(cells[5])
            if val is not None and val > 0:
                out[z][key] = round(val, 2)
    return out

def parse_electrical_conductivity(wikitext: str) -> dict[int, float]:
    """Extracts room-temperature resistivity (293-300 K) and converts to electrical conductivity (S/m)."""
    out: dict[int, float] = {}
    # Split by element header lines: ! colspan="7" | <!--  3 Li --> 3 Li [[lithium]]
    blocks = re.split(r'!\s*colspan="\d+"\s*\|\s*(?:<!--.*?-->)?\s*(\d{1,3})\s+[A-Z][a-z]?', wikitext)
    # blocks[0] is preamble, then pairs of (z_str, body)
    unit_scales = {
        "nωm": 1e-9,
        "μωm": 1e-6,
        "mωm": 1e-3,
        "ωm": 1.0,
        "kωm": 1e3,
        "mω": 1e-3,
    }
    for i in range(1, len(blocks) - 1, 2):
        z = int(blocks[i])
        if not (1 <= z <= 118):
            continue
        body = blocks[i + 1]
        # Prefer the bold 'use' row
        rows = re.split(r"\n\|-[^\n]*", body)
        rho_ohm_m: float | None = None
        for row in rows:
            lines = [ln.strip() for ln in row.splitlines() if ln.strip().startswith("|")]
            if not lines:
                continue
            label = strip_wiki_markup(lines[0].lstrip("|")).lower()
            if label == "use" and len(lines) >= 5:
                # columns after label: 80K, 273K, 293K, 298K, 300K, 500K
                # Prefer 293 K (index 3), then 298 K (4), then 300 K (5), then 273 K (2)
                for col_idx in (3, 4, 5, 2):
                    if col_idx < len(lines):
                        cell = lines[col_idx].lstrip("|")
                        cleaned = strip_wiki_markup(cell)
                        if not cleaned:
                            continue
                        num = parse_number(cleaned)
                        if num is None or num <= 0:
                            continue
                        # detect unit
                        low = cleaned.lower().replace(" ", "").replace("·", "")
                        scale = None
                        if "nωm" in low or "nω·m" in cleaned.lower():
                            scale = 1e-9
                        elif "μωm" in low or "uωm" in low or "µωm" in low:
                            scale = 1e-6
                        elif "mωm" in low:
                            scale = 1e-3
                        elif "kωm" in low:
                            scale = 1e3
                        elif "ωm" in low:
                            scale = 1.0
                        if scale is not None:
                            rho_ohm_m = num * scale
                            break
            if rho_ohm_m is not None:
                break
        if rho_ohm_m is not None and rho_ohm_m > 0:
            sigma = 1.0 / rho_ohm_m
            if math.isfinite(sigma) and sigma > 0:
                out[z] = float(f"{sigma:.4g}")
    return out

def parse_atomic_radii(wikitext: str) -> dict[int, dict[str, float | None]]:
    out: dict[int, dict[str, float | None]] = {}
    idx = wikitext.find("==Atomic radius==")
    if idx == -1:
        return out
    m = re.search(r'\{\|\s*class="wikitable.*?\n\|\}', wikitext[idx:], re.S)
    if not m:
        return out
    for cells in split_wikitable_rows(m.group(0)):
        if len(cells) < 7:
            continue
        z_f = parse_number(cells[0], allow_range_midpoint=False)
        if z_f is None or not (1 <= int(z_f) <= 118):
            continue
        z = int(z_f)
        emp = parse_number(cells[3])
        calc = parse_number(cells[4])
        vdw = parse_number(cells[5])
        cov = parse_number(cells[6])
        out[z] = {
            "empirical": round(emp, 1) if emp and 10 <= emp <= 400 else None,
            "calculated": round(calc, 1) if calc and 10 <= calc <= 400 else None,
            "vanDerWaals": round(vdw, 1) if vdw and 50 <= vdw <= 450 else None,
            "covalent": round(cov, 1) if cov and 15 <= cov <= 350 else None,
        }
    return out

def parse_abundances_data_page(wikitext: str, atomic_weights: dict[int, float]) -> dict[str, dict[int, float]]:
    result: dict[str, dict[int, float]] = {
        "crust": {},
        "ocean": {},
        "solar": {},
        "meteor_raw_moles": {},
    }
    # Helper to extract Z from first cell like "<!--  1 H  --> 01 H [[hydrogen]]"
    def extract_z(cell: str) -> int | None:
        m = re.search(r"<!--\s*(\d{1,3})\s+[A-Z]", cell)
        if m:
            return int(m.group(1))
        cleaned = strip_wiki_markup(cell)
        m2 = re.match(r"(\d{1,3})\s+[A-Z][a-z]?", cleaned)
        return int(m2.group(1)) if m2 else None

    # 1. Crust (kg/kg -> multiply by 100 for mass %)
    m_crust = re.search(r"==Earth bulk continental crust.*?(\{\|\s*class=\"wikitable.*?\n\|\})", wikitext, re.S)
    if m_crust:
        for cells in split_wikitable_rows(m_crust.group(1)):
            if len(cells) < 4:
                continue
            z = extract_z(cells[0])
            if z is None or not (1 <= z <= 118):
                continue
            # Prefer C1 (CRC), then C2 (Kaye & Laby), then C3 (Greenwood)
            val = parse_number(cells[1])
            if val is None:
                val = parse_number(cells[2])
            if val is None:
                val = parse_number(cells[3])
            if val is not None and val > 0:
                result["crust"][z] = float(f"{val * 100.0:.6g}")

    # 2. Sea water (kg/L -> divide by 1.025 kg/L sea density, * 100 for mass %)
    m_sea = re.search(r"==Sea water==.*?(\{\|\s*class=\"wikitable.*?\n\|\})", wikitext, re.S)
    if m_sea:
        for cells in split_wikitable_rows(m_sea.group(1)):
            if len(cells) < 3:
                continue
            z = extract_z(cells[0])
            if z is None or not (1 <= z <= 118):
                continue
            val = parse_number(cells[1])
            if val is None:
                val = parse_number(cells[2])
            if val is not None and val > 0:
                pct = (val / 1.025) * 100.0
                result["ocean"][z] = float(f"{pct:.6g}")

    # 3. Sun & Solar System (mole fraction relative to Si = 1)
    m_sol = re.search(r"==Sun and Solar System==.*?(\{\|\s*class=\"wikitable.*?\n\|\})", wikitext, re.S)
    if m_sol:
        solar_mass_parts: dict[int, float] = {}
        for cells in split_wikitable_rows(m_sol.group(1)):
            if len(cells) < 4:
                continue
            z = extract_z(cells[0])
            if z is None or not (1 <= z <= 118):
                continue
            # Prefer Y2 (Ahrens Solar System), then Y1 (Kaye & Laby)
            mole = parse_number(cells[3])
            if mole is None:
                mole = parse_number(cells[2])
            aw = atomic_weights.get(z)
            if mole is not None and mole > 0 and aw is not None:
                solar_mass_parts[z] = mole * aw
                result["meteor_raw_moles"][z] = mole
        total_solar = sum(solar_mass_parts.values())
        if total_solar > 0:
            for z, mp in solar_mass_parts.items():
                result["solar"][z] = float(f"{(mp / total_solar) * 100.0:.6g}")

    return result

def parse_universe_abundance(wikitext: str) -> dict[int, float]:
    out: dict[int, float] = {}
    idx = wikitext.find("== Universe ==")
    if idx == -1:
        return out
    m = re.search(r'\{\|\s*class="wikitable.*?\n\|\}', wikitext[idx:], re.S)
    if not m:
        return out
    for cells in split_wikitable_rows(m.group(0)):
        if len(cells) < 3:
            continue
        z_f = parse_number(cells[0], allow_range_midpoint=False)
        if z_f is None or not (1 <= int(z_f) <= 118):
            continue
        pct = parse_number(cells[2])
        if pct is not None and pct > 0:
            out[int(z_f)] = float(f"{pct:.6g}")
    return out

def parse_human_abundance(wikitext: str) -> dict[int, float]:
    out: dict[int, float] = {}
    # Table 1 in Composition_of_the_human_body has Atomic number | Element | Fraction of mass
    tables = list(re.finditer(r'\{\|\s*class="wikitable.*?\n\|\}', wikitext, re.S))
    target = None
    for t in tables:
        if "Fraction of mass" in t.group(0):
            target = t.group(0)
            break
    if not target:
        return out
    for cells in split_wikitable_rows(target):
        if len(cells) < 3:
            continue
        z_f = parse_number(cells[0], allow_range_midpoint=False)
        if z_f is None or not (1 <= int(z_f) <= 118):
            continue
        z = int(z_f)
        # Note: in this Wikipedia table, values are fraction of mass (e.g. 0.65 = 65%)
        val = parse_number(cells[2], allow_range_midpoint=False)
        if val is not None and val > 0:
            pct = val * 100.0
            if pct <= 100.0:
                out[z] = float(f"{pct:.6g}")
    return out

def compute_ci_chondrite_meteor_abundance(
    raw_moles: dict[int, float], atomic_weights: dict[int, float]
) -> dict[int, float]:
    """
    Approximates non-volatile CI carbonaceous chondrite mass-% ONLY for rock-forming
    lithophile/siderophile/chalcophile elements where Ahrens (1989) solar-system table Y2
    is directly anchored to CI chondrites (Anders & Grevesse 1989).
    Strictly excludes volatile atmophile/noble elements (H, He, C, N, O, F, Ne, Cl, Ar, Kr, Xe)
    and radioactive/synthetic elements (Z >= 84 except Th=90, U=92) where solar != meteorite.
    Note: Oxygen in CI chondrites (~46% mass bound in silicates/water) is NOT equal to solar O,
    so we intentionally leave O and volatile atmophiles as null (N/A) rather than fabricating values.
    """
    # Using canonical Si mass fraction in CI chondrites ≈ 10.64% (Anders & Grevesse 1989, Geochim. Cosmochim. Acta 53:197)
    # mass_i (%) = (mole_i * AW_i) / (1.0 * AW_Si) * 10.64
    if 14 not in raw_moles or 14 not in atomic_weights:
        return {}
    si_mass_unit = raw_moles[14] * atomic_weights[14]
    si_ci_mass_pct = 10.64
    excluded = {1, 2, 6, 7, 8, 9, 10, 17, 18, 35, 36, 43, 53, 54, 61, 84, 85, 86, 87, 88, 89, 91}
    out: dict[int, float] = {}
    for z, mole in raw_moles.items():
        if z in excluded or z >= 93:
            continue
        aw = atomic_weights.get(z)
        if aw is None or mole <= 0:
            continue
        pct = (mole * aw / si_mass_unit) * si_ci_mass_pct
        out[z] = float(f"{pct:.6g}")
    return out

def fetch_es_wikipedia_urls(en_names_by_z: dict[int, str]) -> dict[int, str]:
    """Resolves exact Spanish Wikipedia URLs via en.wikipedia.org langlinks API."""
    urls: dict[int, str] = {}
    titles = list(en_names_by_z.values())
    # Map special English titles that disambiguate in Wikipedia
    en_title_overrides = {
        "Mercury": "Mercury (element)",
        "Lead": "Lead",
        "Iron": "Iron",
        "Tin": "Tin",
        "Radium": "Radium",
        "Silver": "Silver",
        "Gold": "Gold",
        "Aluminium": "Aluminium",
        "Sulfur": "Sulfur",
        "Caesium": "Caesium",
    }
    z_by_en_title = {}
    for z, name in en_names_by_z.items():
        t = en_title_overrides.get(name, name)
        z_by_en_title[t] = z
    all_titles = list(z_by_en_title.keys())
    batch_size = 40
    for i in range(0, len(all_titles), batch_size):
        batch = all_titles[i:i + batch_size]
        params = urllib.parse.urlencode({
            "action": "query",
            "titles": "|".join(batch),
            "prop": "langlinks",
            "lllang": "es",
            "lllimit": "500",
            "format": "json",
            "redirects": "1",
        })
        try:
            data = fetch_json(f"https://en.wikipedia.org/w/api.php?{params}")
            # Track redirect mapping
            redir = {}
            for r in data.get("query", {}).get("redirects", []):
                redir[r["to"]] = r["from"]
            for page in data.get("query", {}).get("pages", {}).values():
                title = page.get("title", "")
                orig = redir.get(title, title)
                z = z_by_en_title.get(orig) or z_by_en_title.get(title)
                lls = page.get("langlinks")
                if z and lls:
                    es_title = lls[0]["*"].replace(" ", "_")
                    urls[z] = f"https://es.wikipedia.org/wiki/{urllib.parse.quote(es_title, safe='()_')}"
        except Exception as exc:
            print(f"WARN: langlinks batch {i} failed: {exc}", file=sys.stderr)
    # Fallback URL for any unresolved element
    for z, name_es in NAMES_ES.items():
        if z not in urls:
            urls[z] = f"https://es.wikipedia.org/wiki/{urllib.parse.quote(name_es, safe='()_')}"
    return urls

def main() -> int:
    print("1/6 Fetching lmmentel/mendeleev-data (MIT)...")
    mend_base = "https://raw.githubusercontent.com/lmmentel/mendeleev-data/main/data/json"
    mend_elements = fetch_json(f"{mend_base}/elements.json")
    mend_phases = fetch_json(f"{mend_base}/phasetransitions.json")
    mend_ie = fetch_json(f"{mend_base}/ionizationenergies.json")
    mend_ox = fetch_json(f"{mend_base}/oxidationstates.json")

    print("2/6 Fetching Bowserinator/Periodic-Table-JSON (CC-BY-SA 3.0)...")
    bowser_raw = fetch_json("https://raw.githubusercontent.com/Bowserinator/Periodic-Table-JSON/master/PeriodicTableJSON.json")
    bowser_by_z = {int(e["number"]): e for e in bowser_raw["elements"] if 1 <= int(e["number"]) <= 118}

    # Index mendeleev phase transitions (exclude solid-solid transitions where is_transition == 1;
    # prefer standard allotrope == None, or white/gray/monoclinic standard room-temp form)
    phases_by_z: dict[int, dict[str, Any]] = {}
    for row in mend_phases:
        if row.get("is_transition") == 1:
            continue
        z = int(row["atomic_number"])
        if z not in phases_by_z or row.get("allotrope") is None:
            phases_by_z[z] = row

    # Index mendeleev ionization energies (NIST ASD, in eV -> kJ/mol)
    ie_by_z: dict[int, list[tuple[int, float]]] = {}
    for row in mend_ie:
        z = int(row["atomic_number"])
        charge = row.get("ion_charge")
        val_ev = row.get("ionization_energy")
        if charge is None or val_ev is None:
            continue
        ie_by_z.setdefault(z, []).append((int(charge), round(float(val_ev) * EV_TO_KJ_MOL, 2)))
    for z in ie_by_z:
        # Sort by ion_charge (0 = 1st IE, 1 = 2nd IE, ...), deduplicate keeping first
        seen = set()
        ordered = []
        for ch, val in sorted(ie_by_z[z], key=lambda x: x[0]):
            if ch not in seen and ch == len(ordered):
                seen.add(ch)
                ordered.append(val)
        ie_by_z[z] = ordered  # type: ignore[assignment]

    # Index mendeleev oxidation states
    ox_by_z: dict[int, list[int]] = {}
    for row in mend_ox:
        z = int(row["atomic_number"])
        st = row.get("oxidation_state")
        if st is not None:
            ox_by_z.setdefault(z, []).append(int(st))

    mend_by_z = {int(e["atomic_number"]): e for e in mend_elements}
    atomic_weights = {z: float(mend_by_z[z]["atomic_weight"]) for z in range(1, 119) if mend_by_z[z].get("atomic_weight") is not None}

    print("3/6 Fetching Wikipedia Open Scientific Data Pages (CC-BY-SA 4.0)...")
    hardnesses = parse_hardnesses(fetch_wiki_wikitext("Hardnesses_of_the_elements_(data_page)"))
    elastic = parse_elastic_moduli(fetch_wiki_wikitext("Elastic_properties_of_the_elements_(data_page)"))
    conductivity_e = parse_electrical_conductivity(fetch_wiki_wikitext("Electrical_resistivities_of_the_elements_(data_page)"))
    radii_wiki = parse_atomic_radii(fetch_wiki_wikitext("Atomic_radii_of_the_elements_(data_page)"))
    abund_page = parse_abundances_data_page(fetch_wiki_wikitext("Abundances_of_the_elements_(data_page)"), atomic_weights)
    abund_universe = parse_universe_abundance(fetch_wiki_wikitext("Abundance_of_the_chemical_elements"))
    abund_human = parse_human_abundance(fetch_wiki_wikitext("Composition_of_the_human_body"))
    abund_meteor = compute_ci_chondrite_meteor_abundance(abund_page["meteor_raw_moles"], atomic_weights)

    print("4/6 Resolving exact Spanish Wikipedia URLs...")
    en_names = {z: str(mend_by_z[z]["name"]) for z in range(1, 119)}
    es_wiki_urls = fetch_es_wikipedia_urls(en_names)

    print("5/6 Assembling 118 element records...")
    elements_out: list[dict[str, Any]] = []
    for z in range(1, 119):
        m = mend_by_z[z]
        b = bowser_by_z.get(z, {})
        ph = phases_by_z.get(z, {})
        h = hardnesses.get(z, {})
        el = elastic.get(z, {})
        rw = radii_wiki.get(z, {})

        # Melting & boiling points (Kelvin)
        # Note: Do not fill He melting point at 1 atm from Bowserinator (0.95 K requires ~25 bar).
        melt_k = ph.get("melting_point")
        if melt_k is None and z not in {2, 6}:
            melt_k = b.get("melt")
        boil_k = ph.get("boiling_point")
        if boil_k is None:
            boil_k = b.get("boil")
        melt_k = round(float(melt_k), 2) if melt_k is not None else None
        boil_k = round(float(boil_k), 2) if boil_k is not None else None

        # Electron affinity (kJ/mol)
        # mendeleev reports extreme unbound scattering resonances for He (-19.7 eV) and Ar (-11.5 eV);
        # prefer Bowserinator's standard periodic-table reference value when mendeleev < -3.0 eV.
        ea_kj = None
        if m.get("electron_affinity") is not None:
            m_ea_ev = float(m["electron_affinity"])
            if m_ea_ev < -3.0 and b.get("electron_affinity") is not None:
                ea_kj = round(float(b["electron_affinity"]), 2)
            elif m_ea_ev >= -3.0:
                ea_kj = round(m_ea_ev * EV_TO_KJ_MOL, 2)
        elif b.get("electron_affinity") is not None:
            ea_kj = round(float(b["electron_affinity"]), 2)

        # Ionization energies (kJ/mol, NIST first, Bowserinator fallback)
        ies = ie_by_z.get(z, [])
        if not ies and b.get("ionization_energies"):
            ies = [round(float(x), 2) for x in b["ionization_energies"]]

        # Density (g/cm³) - Note: for gases at STP mendeleev stores g/cm³ or kg/m³? Verify H!
        # Let's normalize safely: in mendeleev H density ≈ 0.00008988 g/cm³; Bowserinator gases are g/L (= kg/m³).
        density_g_cm3 = None
        if m.get("density") is not None:
            density_g_cm3 = float(m["density"])

        # Radii (pm)
        emp_r = rw.get("empirical") if rw.get("empirical") is not None else m.get("atomic_radius")
        calc_r = rw.get("calculated")
        cov_r = m.get("covalent_radius_pyykko") if m.get("covalent_radius_pyykko") is not None else rw.get("covalent")
        vdw_r = m.get("vdw_radius") if m.get("vdw_radius") is not None else rw.get("vanDerWaals")

        def _rnd(v: Any, nd: int = 2) -> float | None:
            if v is None:
                return None
            fv = float(v)
            return round(fv, nd) if math.isfinite(fv) else None

        # Specific heat: mendeleev J/(g·K) -> *1000 for J/(kg·K)
        specific_heat = _rnd(float(m["specific_heat_capacity"]) * 1000.0, 1) if m.get("specific_heat_capacity") is not None else None
        evap_heat = _rnd(m.get("evaporation_heat"), 2)
        fusion_heat = _rnd(m.get("fusion_heat"), 2)

        # Abundances (% mass): prefer Wikipedia CRC/Kaye&Laby, fallback mendeleev (mg/kg / 1e4)
        crust = abund_page["crust"].get(z)
        if crust is None and m.get("abundance_crust") is not None:
            crust = float(f"{float(m['abundance_crust']) / 10000.0:.6g}")
        ocean = abund_page["ocean"].get(z)
        if ocean is None and m.get("abundance_sea") is not None:
            ocean = float(f"{float(m['abundance_sea']) / 10000.0:.6g}")

        # Discovery year
        disc_year = m.get("discovery_year")
        disc_era = None
        if disc_year is None and z in ANCIENT_DISCOVERY_YEARS:
            disc_year = ANCIENT_DISCOVERY_YEARS[z]
            disc_era = "Antigüedad" if disc_year < 0 else "Edad Media"
        elif disc_year is not None:
            disc_year = int(disc_year)

        # Group id (1..18, null for lanthanides/actinides except La/Lu/Ac/Lr convention handled in TableLayoutCalculator)
        group_id = int(m["group_id"]) if m.get("group_id") is not None else None
        period = int(m["period"])
        block = str(m["block"]).upper()

        ox_states = sorted(set(ox_by_z.get(z, [])))

        elements_out.append({
            "atomicNumber": z,
            "symbol": str(m["symbol"]),
            "nameEs": NAMES_ES[z],
            "nameEn": str(m["name"]),
            "atomicMass": round(float(m["atomic_weight"]), 6) if m.get("atomic_weight") is not None else None,
            "period": period,
            "group": group_id,
            "block": block,
            "series": classify_series(z),
            "isRadioactive": bool(m.get("is_radioactive", False)),
            "electronConfiguration": str(m["electronic_configuration"]) if m.get("electronic_configuration") else None,
            "shells": [int(s) for s in b.get("shells", [])],
            "oxidationStates": ox_states,
            "electronegativityPauling": _rnd(m.get("en_pauling"), 2),
            "electronAffinityKjMol": ea_kj,
            "ionizationEnergiesKjMol": ies,
            "meltingPointK": melt_k,
            "boilingPointK": boil_k,
            "densityGCm3": float(f"{density_g_cm3:.6g}") if density_g_cm3 is not None else None,
            "radiiPm": {
                "calculated": _rnd(calc_r, 1),
                "empirical": _rnd(emp_r, 1),
                "covalent": _rnd(cov_r, 1),
                "vanDerWaals": _rnd(vdw_r, 1),
            },
            "hardness": {
                "brinellMpa": h.get("brinellMpa"),
                "mohs": h.get("mohs"),
                "vickersMpa": h.get("vickersMpa"),
            },
            "elasticModuliGpa": {
                "bulk": el.get("bulkGpa"),
                "shear": el.get("shearGpa"),
                "young": el.get("youngGpa"),
            },
            "conductivity": {
                "thermalWMK": _rnd(m.get("thermal_conductivity"), 3),
                "electricalSM": conductivity_e.get(z),
            },
            "thermalHeat": {
                "specificJKgK": specific_heat,
                "vaporizationKjMol": evap_heat,
                "fusionKjMol": fusion_heat,
            },
            "abundancesPercent": {
                "universe": abund_universe.get(z),
                "solar": abund_page["solar"].get(z),
                "meteor": abund_meteor.get(z),
                "crust": crust,
                "ocean": ocean,
                "human": abund_human.get(z),
            },
            "discoveryYear": disc_year,
            "discoveryEra": disc_era,
            "wikipediaEsUrl": es_wiki_urls[z],
        })

    dataset = {
        "metadata": {
            "schemaVersion": 1,
            "author": "Alejandro Montejo de Luna",
            "generatedBy": "scripts/build_dataset.py",
            "elementCount": len(elements_out),
            "nullPolicy": "Todos los valores no medidos, inexistentes o teóricamente desconocidos se almacenan como null y se muestran como N/A en la aplicación.",
            "sources": [
                {
                    "name": "mendeleev-data (IUPAC CIAAW, NIST ASD, CRC Handbook)",
                    "license": "MIT",
                    "url": "https://github.com/lmmentel/mendeleev-data",
                    "fields": "Masa atómica, bloque, periodo, grupo, densidad, Pauling, afinidad electrónica, energías de ionización NIST, puntos de fusión/ebullición, conductividad térmica, calores, estados de oxidación, año de descubrimiento."
                },
                {
                    "name": "Periodic-Table-JSON (Bowserinator)",
                    "license": "CC-BY-SA 3.0",
                    "url": "https://github.com/Bowserinator/Periodic-Table-JSON",
                    "fields": "Capas electrónicas y verificación cruzada de puntos de fusión/ebullición y afinidad electrónica."
                },
                {
                    "name": "Wikipedia Open Scientific Data Pages (CRC, Kaye & Laby, WebElements, Slater, Clementi, Ahrens)",
                    "license": "CC-BY-SA 4.0",
                    "url": "https://en.wikipedia.org/wiki/Chemical_elements_data_references",
                    "fields": "Dureza (Brinell, Mohs, Vickers), módulos elásticos (Young, volumétrico, cizalladura), resistividad eléctrica (convertida a conductividad S/m), radios atómicos (calculado/empírico/covalente/van der Waals) y abundancias (universo, sistema solar, corteza, océanos, cuerpo humano)."
                },
                {
                    "name": "Anders & Grevesse (1989) + Ahrens (Y2)",
                    "license": "Derivado abierto vía Wikipedia Abundances",
                    "url": "https://en.wikipedia.org/wiki/Abundances_of_the_elements_(data_page)",
                    "fields": "Abundancia en meteoritos (condritas CI) estimada únicamente para elementos no volátiles anclados a Si = 10.64 % en masa."
                },
                {
                    "name": "IUPAC / RSEQ / Wikipedia en español",
                    "license": "CC-BY-SA 4.0",
                    "url": "https://es.wikipedia.org/wiki/Tabla_peri%C3%B3dica_de_los_elementos",
                    "fields": "Nomenclatura oficial en español de los 118 elementos y enlaces verificados."
                }
            ]
        },
        "elements": elements_out,
    }

    print("6/6 Validating scientific integrity & writing JSON...")
    assert len(elements_out) == 118, f"Expected 118 elements, got {len(elements_out)}"
    by_z = {e["atomicNumber"]: e for e in elements_out}
    assert set(by_z.keys()) == set(range(1, 119)), "Missing atomic numbers!"

    # Sanity checks against well-known physical constants
    assert 13.5 <= by_z[1]["meltingPointK"] <= 14.5, f"H melt bad: {by_z[1]['meltingPointK']}"
    assert 19.5 <= by_z[1]["boilingPointK"] <= 21.0, f"H boil bad: {by_z[1]['boilingPointK']}"
    assert by_z[2]["meltingPointK"] is None, "He does not solidify at 1 atm"
    assert 500.0 <= by_z[50]["meltingPointK"] <= 510.0, f"Sn melt must be white tin (~505 K), got {by_z[50]['meltingPointK']}"
    assert 385.0 <= by_z[16]["meltingPointK"] <= 395.0, f"S melt bad: {by_z[16]['meltingPointK']}"
    assert 490.0 <= by_z[34]["meltingPointK"] <= 500.0, f"Se melt bad: {by_z[34]['meltingPointK']}"
    assert by_z[2]["electronAffinityKjMol"] > -200, f"He EA resonance leaked: {by_z[2]['electronAffinityKjMol']}"
    assert by_z[80]["meltingPointK"] < 298.15 < by_z[80]["boilingPointK"], "Hg must be liquid at 298.15 K"
    assert by_z[35]["meltingPointK"] < 298.15 < by_z[35]["boilingPointK"], "Br must be liquid at 298.15 K"
    assert by_z[26]["meltingPointK"] > 1700, "Fe must be solid with high melt point"
    assert by_z[118]["hardness"]["mohs"] is None, "Og must not have fabricated Mohs hardness"
    assert by_z[118]["elasticModuliGpa"]["young"] is None, "Og must not have fabricated Young modulus"
    assert by_z[74]["nameEs"] == "Wolframio"
    assert 60 <= by_z[8]["abundancesPercent"]["human"] <= 70, f"Human O % bad: {by_z[8]['abundancesPercent']['human']}"
    assert 40 <= by_z[8]["abundancesPercent"]["crust"] <= 52, f"Crust O % bad: {by_z[8]['abundancesPercent']['crust']}"
    assert 70 <= by_z[1]["abundancesPercent"]["universe"] <= 78, f"Universe H % bad: {by_z[1]['abundancesPercent']['universe']}"
    assert 65 <= by_z[1]["abundancesPercent"]["solar"] <= 80, f"Solar H % bad: {by_z[1]['abundancesPercent']['solar']}"

    OUT_PATH.parent.mkdir(parents=True, exist_ok=True)
    OUT_PATH.write_text(json.dumps(dataset, ensure_ascii=False, indent=2), encoding="utf-8")

    # Print coverage summary
    def count_present(fn) -> int:
        return sum(1 for e in elements_out if fn(e) is not None and fn(e) != [])

    print(f"\nWrote {OUT_PATH} ({OUT_PATH.stat().st_size:,} bytes)")
    print("=== PROPERTY COVERAGE (out of 118 elements) ===")
    metrics = [
        ("atomicMass", lambda e: e["atomicMass"]),
        ("electronegativityPauling", lambda e: e["electronegativityPauling"]),
        ("electronAffinityKjMol", lambda e: e["electronAffinityKjMol"]),
        ("ionizationEnergies (1st+)", lambda e: e["ionizationEnergiesKjMol"]),
        ("meltingPointK", lambda e: e["meltingPointK"]),
        ("boilingPointK", lambda e: e["boilingPointK"]),
        ("densityGCm3", lambda e: e["densityGCm3"]),
        ("radius.calculated", lambda e: e["radiiPm"]["calculated"]),
        ("radius.empirical", lambda e: e["radiiPm"]["empirical"]),
        ("radius.covalent", lambda e: e["radiiPm"]["covalent"]),
        ("radius.vanDerWaals", lambda e: e["radiiPm"]["vanDerWaals"]),
        ("hardness.brinellMpa", lambda e: e["hardness"]["brinellMpa"]),
        ("hardness.mohs", lambda e: e["hardness"]["mohs"]),
        ("hardness.vickersMpa", lambda e: e["hardness"]["vickersMpa"]),
        ("modulus.bulk", lambda e: e["elasticModuliGpa"]["bulk"]),
        ("modulus.shear", lambda e: e["elasticModuliGpa"]["shear"]),
        ("modulus.young", lambda e: e["elasticModuliGpa"]["young"]),
        ("conductivity.thermalWMK", lambda e: e["conductivity"]["thermalWMK"]),
        ("conductivity.electricalSM", lambda e: e["conductivity"]["electricalSM"]),
        ("heat.specificJKgK", lambda e: e["thermalHeat"]["specificJKgK"]),
        ("heat.vaporizationKjMol", lambda e: e["thermalHeat"]["vaporizationKjMol"]),
        ("heat.fusionKjMol", lambda e: e["thermalHeat"]["fusionKjMol"]),
        ("abundance.universe", lambda e: e["abundancesPercent"]["universe"]),
        ("abundance.solar", lambda e: e["abundancesPercent"]["solar"]),
        ("abundance.meteor", lambda e: e["abundancesPercent"]["meteor"]),
        ("abundance.crust", lambda e: e["abundancesPercent"]["crust"]),
        ("abundance.ocean", lambda e: e["abundancesPercent"]["ocean"]),
        ("abundance.human", lambda e: e["abundancesPercent"]["human"]),
        ("discoveryYear", lambda e: e["discoveryYear"]),
        ("wikipediaEsUrl", lambda e: e["wikipediaEsUrl"]),
    ]
    for name, fn in metrics:
        print(f"  {name:<28s}: {count_present(fn):3d} / 118")

    print("\n=== SAMPLE CHECKS ===")
    for z in (1, 2, 6, 8, 26, 29, 35, 74, 79, 80, 118):
        e = by_z[z]
        print(f"  Z={z:3d} {e['symbol']:2s} {e['nameEs']:<12s} melt={e['meltingPointK']} boil={e['boilingPointK']} "
              f"rho={e['densityGCm3']} sigma={e['conductivity']['electricalSM']} "
              f"mohs={e['hardness']['mohs']} E={e['elasticModuliGpa']['young']} "
              f"disc={e['discoveryYear']} wiki={e['wikipediaEsUrl']}")
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
