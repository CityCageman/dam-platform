#!/usr/bin/env bash
# 安全回归门禁：检查已修复的高风险项是否被回退
set -u
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
FAIL=0
fail(){ echo "[FAIL] $*"; FAIL=1; }
ok(){ echo "[ OK ] $*"; }

# 1. 产品服务默认绑定 loopback，gateway 除外
for f in "$ROOT"/codebase/backend/*/src/main/resources/application.yml; do
  case "$f" in *platform-gateway*) continue;; esac
  grep -q 'SERVER_ADDRESS:127.0.0.1' "$f" || fail "服务未默认绑定 loopback: $f"
done
ok "业务服务默认 loopback 绑定检查"

# 2. 默认密钥
if grep -Rq 'dam-platform-crypto-secret-2026' "$ROOT/codebase/backend" --include='*.java' --exclude-dir=target; then
  fail '代码仍存在默认 crypto secret'
else
  ok '默认 crypto secret 已移除'
fi

# 3. 演示口令
if grep -Rq 'admin123\|Dam@2026' "$ROOT/codebase/frontend/src/views/auth/Login.vue"; then
  fail '登录页仍存在演示口令'
else
  ok '登录页演示口令已移除'
fi

# 4. Nginx 安全头
for f in "$ROOT/deploy/nginx.conf" "$ROOT/deploy/nginx.frontend.template"; do
  [ -f "$f" ] || continue
  grep -q 'X-Content-Type-Options' "$f" || fail "Nginx 缺少安全头: $f"
done
ok 'Nginx 安全响应头检查'

# 5. Maven 产品间直接依赖
python3 - "$ROOT" <<'PY'
import sys,glob,os,xml.etree.ElementTree as ET
root=sys.argv[1]; ns={'m':'http://maven.apache.org/POM/4.0.0'}
mods={os.path.basename(os.path.dirname(p)) for p in glob.glob(root+'/codebase/backend/*/pom.xml')}
bad=[]
for p in glob.glob(root+'/codebase/backend/*/pom.xml'):
 n=os.path.basename(os.path.dirname(p)); r=ET.parse(p).getroot()
 for d in r.findall('.//m:dependencies/m:dependency',ns):
  a=d.findtext('m:artifactId',default='',namespaces=ns)
  if d.findtext('m:groupId',default='',namespaces=ns)=='com.dam' and a in mods and a not in (n,'platform-common'):
   bad.append((n,a))
if bad: print('[FAIL] 产品 Maven 交叉依赖:',bad); raise SystemExit(1)
print('[ OK ] 产品 Maven 无交叉依赖')
PY

# 6. 默认登录页默认填充
if grep -Rq "password: 'Dam@2026'\|password: 'admin123'" "$ROOT/codebase/frontend/src"; then fail '登录页存在默认密码'; else ok '登录页无默认密码'; fi

exit "$FAIL"
