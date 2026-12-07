# -*- coding: utf-8 -*-
"""从 CAPABILITY_189.csv 重建 capability 生成脚本所需的 xmind 结构（临时文件丢失时使用）。"""
import csv, json
from pathlib import Path
root = Path(__file__).resolve().parents[2]
rows = list(csv.DictReader(open(root / 'document/CAPABILITY_189.csv', encoding='utf-8-sig')))
domains = []
dmap = {}
for r in rows:
    domain = r['能力域']
    if domain not in dmap:
        dmap[domain] = {}
        domains.append(domain)
    code, name = r['模块编码'], r['模块名称']
    key = (code, name)
    dmap[domain].setdefault(key, [])
    dmap[domain][key].append(r['能力项'])
attached = []
for domain in domains:
    modules = []
    for (code, name), caps in dmap[domain].items():
        modules.append({'title': f'{code}-{name}', 'children': {'attached': [{'title': c} for c in caps]}})
    attached.append({'title': domain, 'children': {'attached': modules}})
data = [{'rootTopic': {'title': '数据中台', 'children': {'attached': attached}}}]
out = Path('/tmp/xmind_parse/content.json')
out.parent.mkdir(parents=True, exist_ok=True)
out.write_text(json.dumps(data, ensure_ascii=False), encoding='utf-8')
print('rebuilt', out, 'domains', len(domains), 'leaves', len(rows))
