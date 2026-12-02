#!/usr/bin/env bash
# 构建产品交付套件：主产品 + requiresProducts 递归依赖包
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
CODE="${1:?usage: build-delivery.sh <CODE> [version]}"
VERSION="${2:-1.0.0}"
python3 - "$ROOT" "$CODE" "$VERSION" <<'PY'
import sys,yaml,glob,os,shutil,subprocess
from pathlib import Path
root,code,version=sys.argv[1],sys.argv[2],sys.argv[3]
manifests={}
for p in glob.glob(root+'/products/*/product.yaml'):
    d=yaml.safe_load(open(p)); manifests[d['code']]=(Path(p).parent,d)
def closure(c,seen=None):
    seen=seen or []
    if c in seen: return seen
    seen.append(c)
    for dep in manifests[c][1].get('requiresProducts',[]) or []:
        closure(dep,seen)
    return seen
codes=closure(code)
main_dir=manifests[code][0]
out=main_dir/'dist'/f'{code}-suite-{version}'
shutil.rmtree(out,ignore_errors=True); (out/'packages').mkdir(parents=True)
lines=['# %s 产品交付套件'%code,'', '包含产品：'+', '.join(codes),'', '## 安装顺序','']
for c in codes:
    folder,d=manifests[c]
    tar=folder/'dist'/f'{c}-{version}.tar.gz'
    if not tar.exists():
        raise SystemExit(f'missing package: {tar}')
    shutil.copy2(tar,out/'packages'/tar.name)
    lines.append(f'{len(lines)-5}. {c} {d["name"]} -> `packages/{tar.name}`')
lines += ['', '## 说明','', '每个产品包仍使用自己的数据库实例；先安装依赖产品，再安装主产品。','', '```bash','cd packages','for p in ' + ' '.join(f'{c}-{version}.tar.gz' for c in reversed(codes)) + '; do tar -xzf "$p"; done','```','']
(out/'README.md').write_text('\n'.join(lines)+'\n')
arc=main_dir/'dist'/f'{code}-suite-{version}.tar.gz'
if arc.exists(): arc.unlink()
subprocess.run(['tar','-czf',str(arc),'-C',str(main_dir/'dist'),out.name],check=True)
print(f'suite: {arc}')
PY
