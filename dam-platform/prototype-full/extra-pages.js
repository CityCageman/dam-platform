/* 全模块二级页面与驾驶舱：在 app.js 基础上追加，保持原 35 页不变 */
(function(){
  const DEFS = [
    ['domains','主题域','DAM · 数据资产','asset-catalog',['主题域管理','资产分布','责任边界','数据地图','权限']],
    ['catalog-detail','资产详情','DAM · 数据资产','asset-catalog',['基本信息','字段','血缘','质量','版本','发布状态']],
    ['data-sources','数据源','DAM · 数据资产','asset-catalog',['数据源连接','采集任务','元数据同步','异常重试']],
    ['standard-categories','标准分类','DGP · 数据治理','governance-standard',['分类树','标准归口','标准值','版本']],
    ['standard-naming','命名规范','DGP · 数据治理','governance-standard',['命名规则','正则校验','自动稽核','违规列表']],
    ['standard-versions','标准版本','DGP · 数据治理','governance-standard',['版本列表','差异对比','回滚','审批发布']],
    ['quality-closure','质量问题闭环','DGP · 数据治理','governance-quality',['质量问题','默认派单','整改','复核','关闭']],
    ['security-policies','安全策略','DGP · 数据治理','governance-security',['行级策略','列级策略','脱敏','优先级','冲突校验']],
    ['scheduler-operations','调度运维','DPM · 平台管理','platform-scheduler',['运行记录','手动派发','重跑','补数','暂停恢复']],
    ['scheduler-resources','调度资源组','DPM · 平台管理','platform-scheduler',['资源组','队列','槽位','配额隔离']],
    ['task-center-operations','任务运维','DPM · 平台管理','platform-task-center',['运行实例','日志','重试','取消','SLA 告警']],
    ['system-config-governance','治理配置','DPM · 平台管理','platform-system',['质量配置','标准配置','安全配置','参数校验','审计']],
    ['system-config-mgw','模型网关配置','DPM · 平台管理','ai-model-gateway',['供应商','路由','健康检查','API Key','限流']],
    ['system-config-sys','系统参数','DPM · 平台管理','platform-system',['租户','用户','组织','参数','通知']],
    ['profile','个人中心','DPM · 平台管理','platform-auth',['个人资料','角色权限','修改密码','登录记录']],
    ['integration-checkpoints','同步位点','DAP · 数据集成','access-integration',['位点保存','位点查询','增量水位','断点续传']],
    ['integration-streams','消息与 CDC','DAP · 数据集成','access-integration',['CDC 订阅','消息接入','消费状态','重放']],
    ['develop-sql-editor','SQL 编辑器','DPP · 数据开发','processing-develop',['SQL 编辑','格式化','试运行','结果预览','版本']],
    ['develop-governance','开发治理','DPP · 数据开发','processing-develop',['SQL 规范','权限','发布审批','任务质量']],
    ['models-governance','模型治理','DPP · 数据开发','processing-model',['模型审批','模型变更','DDL 执行','模型血缘']],
    ['data-service-governance','数据服务治理','DSP · 数据服务','service-api',['API 版本','发布下线','配额','限流','调用审计']],
    ['metrics-governance','指标治理','DAN · 数据分析','analytics-metric',['指标版本','指标审批','发布校验','通知','指标血缘']],
    ['metrics-semantics','语义模型','DAN · 数据分析','analytics-metric',['语义模型','维度映射','时间粒度','查询改写']],
    ['reports-subscriptions','报表订阅','DAN · 数据分析','analytics-report',['订阅配置','启用停用','定时扫描','邮件投递','日志']],
    ['reports-self-service','自助分析','DAN · 数据分析','analytics-report',['SQL 查询','结果表格','保存查询','加载查询']],
    ['reports-designer','报表设计','DAN · 数据分析','analytics-report',['布局 JSON','字段绑定','图表','预览','发布']],
    ['agent-tasks','AI 任务','AI · 智能能力','ai-workbench',['任务列表','任务详情','Prompt','结果审核','任务日志']],
    ['agent-governance','AI 治理','AI · 智能能力','ai-workbench',['AI 审核','AI 评测','低分通知','反馈','模型治理']],
    ['app-home','应用首页','DAPP · 数据应用','app-studio',['我的应用','最近使用','快捷入口','应用创建']],
  ];
  const COCKPIT = [
    ['cockpit-executive','领导驾驶舱','全院数据资产与治理成效','platform-portal'],
    ['cockpit-governance','治理驾驶舱','标准/质量/安全/生命周期/血缘','platform-portal'],
    ['cockpit-security','安全驾驶舱','敏感数据、访问审批与审计风险','platform-portal'],
    ['cockpit-ops','运维驾驶舱','服务、任务、告警、成本与 SLA','platform-portal'],
    ['cockpit-business','业务驾驶舱','门诊、住院、收入、科室与运营指标','platform-portal'],
    ['cockpit-department','科室驾驶舱','科室资产、质量、指标与运营对比','platform-portal'],
    ['cockpit-developer','开发驾驶舱','数据开发、任务、模型与发布','platform-portal'],
    ['cockpit-super','超级管理员驾驶舱','平台、租户、系统与安全总览','platform-portal'],
  ];
  const IC = {domains:'layers','catalog-detail':'doc','data-sources':'db','standard-categories':'book','standard-naming':'check','standard-versions':'clock','quality-closure':'ticket','security-policies':'shield','scheduler-operations':'play','scheduler-resources':'layers','task-center-operations':'ticket','system-config-governance':'gear','system-config-mgw':'target','system-config-sys':'gear','profile':'user','integration-checkpoints':'clock','integration-streams':'lineage','develop-sql-editor':'play','develop-governance':'shield','models-governance':'check','data-service-governance':'shield','metrics-governance':'check','metrics-semantics':'layers','reports-subscriptions':'bell','reports-self-service':'play','reports-designer':'layout','agent-tasks':'check','agent-governance':'shield','app-home':'grid'};
  const pages = {};
  const titles = {}, crumbs = {}, navMerge = {};
  const K = (label,val,delta,note,color,bg,ic) => ({label,val,delta,note,color,bg,ic,spark:[3,5,4,7,6,9,8,11]});
  function add(key,title,group,service,caps,kind='table'){
    const n = Object.keys(pages).length + 1;
    const badge = group.split(' · ')[0];
    const kpis = [
      K('数量','128','+12','当前','#2563EB','#EFF6FF','target'),
      K('已启用','96','75%','占比','#0D9488','#F0FDFA','check'),
      K('待处理','12','+3','待办','#D97706','#FFFBEB','warn'),
      K('本月新增','24','+8','本月','#16A34A','#F0FDF4','upload'),
    ];
    const rows = [
      [`${title} 示例 01`,`MOD-${String(n).padStart(3,'0')}`,`负责人 ${n%3+1}`,'已启用','2026-11-02 09:00'],
      [`${title} 示例 02`,`MOD-${String(n+1).padStart(3,'0')}`,`负责人 ${n%3+2}`,'已启用','2026-11-01 16:20'],
      [`${title} 示例 03`,`MOD-${String(n+2).padStart(3,'0')}`,`负责人 ${n%3+1}`,'待处理','2026-10-31 11:10'],
      [`${title} 示例 04`,`MOD-${String(n+3).padStart(3,'0')}`,`负责人 ${n%3+2}`,'草稿','2026-10-30 14:30'],
    ].map(r=>[r[0],r[1],r[2],{text:r[3],color:r[3]==='已启用'?'green':r[3]==='待处理'?'amber':'gray'},r[4]]);
    pages[key] = {badge,title,sub:`${title} · 全模块原型`,service,kpis,tabs:['列表','配置','记录'],table:{head:['名称','编码','负责人','状态','更新时间'],rows},cap:caps,kind,insight:`${title} 模块已纳入全模块原型，覆盖核心结构与操作入口。`,cards:[]};
    titles[key]=title; crumbs[key]=group; navMerge[group]=navMerge[group]||[];
    navMerge[group].push({key,label:title,icon:IC[key]||'grid'});
  }
  DEFS.forEach(d=>add(...d));
  COCKPIT.forEach(c=>{
    add(c[0],c[1],'驾驶舱',c[3],['核心指标','趋势','待办','明细','对比','导出']);
    pages[c[0]].kind='cards';
    pages[c[0]].cards = pages[c[0]].kpis.map(k=>({title:k.label,value:k.val,sub:k.note,color:k.color,bg:k.bg,icon:k.ic}));
    pages[c[0]].sub = c[2];
  });
  window.EXTRA_PAGES_EXTRA = pages;
  window.TITLE_EXTRA = titles;
  window.CRUMB_EXTRA = crumbs;
  window.NAV_MERGE = navMerge;
})();
