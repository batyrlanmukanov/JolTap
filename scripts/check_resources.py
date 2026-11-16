"""Check resource key parity, format arguments, and accidental embedded Russian UI copy."""
from pathlib import Path
import re
import xml.etree.ElementTree as ET
root = Path(__file__).resolve().parents[1] / 'app/src/main'
resources = {}
for folder in ('values', 'values-ru', 'values-kk'):
    entries = [e for e in ET.parse(root / 'res' / folder / 'strings.xml').getroot() if e.get('translatable') != 'false']
    names = [e.attrib['name'] for e in entries]
    assert len(names) == len(set(names)), f'Duplicate keys in {folder}'
    resources[folder] = {e.attrib['name']: e.text or '' for e in entries}
base = resources['values']
for folder, strings in resources.items():
    assert strings.keys() == base.keys(), f'Resource keys differ: {folder}'
    for key, text in strings.items():
        assert sorted(re.findall(r'%\d+\$[sd]', text)) == sorted(re.findall(r'%\d+\$[sd]', base[key])), f'Format arguments differ: {folder}/{key}'
for source in (root / 'java').rglob('*.kt'):
    assert not re.search(r'"[^"\n]*[А-Яа-яЁё][^"\n]*"', source.read_text(encoding='utf-8')), f'Embedded Russian copy: {source}'
print(f'PASS: {len(base)} keys in each of 3 locales; placeholders match; no embedded Russian UI literals.')
assert any('Қ' in text or 'қ' in text for text in resources['values-kk'].values()), 'Kazakh translation missing'
print('Kazakh translations are present; terminology review remains a team acceptance task.')
