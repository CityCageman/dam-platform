/* DAM 平台可点击原型 · 无依赖，直接打开 index.html */
'use strict';

/* ------------------------------ icons ------------------------------ */
const ICONS = {
  grid:'<rect x="3" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="3" width="7" height="7" rx="1.5"/><rect x="3" y="14" width="7" height="7" rx="1.5"/><rect x="14" y="14" width="7" height="7" rx="1.5"/>',
  folder:'<path d="M3 6h6l2 2h10v11H3z"/>',
  db:'<ellipse cx="12" cy="6" rx="8" ry="3"/><path d="M4 6v12c0 1.7 3.6 3 8 3s8-1.3 8-3V6"/><path d="M4 12c0 1.7 3.6 3 8 3s8-1.3 8-3"/>',
  model:'<rect x="3" y="3" width="18" height="18" rx="2"/><path d="M3 9h18M9 21V9"/>',
  lineage:'<circle cx="5" cy="6" r="2.5"/><circle cx="19" cy="6" r="2.5"/><circle cx="12" cy="18" r="2.5"/><path d="M7.5 6h9M6 8l4.5 7.5M18 8l-4.5 7.5"/>',
  doc:'<path d="M6 2h8l4 4v16H6z"/><path d="M14 2v5h4M9 12h6M9 16h6"/>',
  check:'<circle cx="12" cy="12" r="9"/><path d="M8 12l3 3 5-6"/>',
  shield:'<path d="M12 3l8 3v6c0 5-3.5 8-8 9.5C7.5 20 4 17 4 12V6z"/>',
  clock:'<circle cx="12" cy="12" r="9"/><path d="M12 7v5l3.5 2"/>',
  ticket:'<path d="M3 8h18v3a2 2 0 000 4v3H3v-3a2 2 0 000-4z"/><path d="M9 8v10" stroke-dasharray="2 2"/>',
  spark:'<path d="M12 2l2.4 6.6L21 11l-6.6 2.4L12 20l-2.4-6.6L3 11l6.6-2.4z"/>',
  gear:'<circle cx="12" cy="12" r="3.2"/><circle cx="12" cy="12" r="8"/><path d="M12 4v2M12 18v2M4 12h2M18 12h2"/>',
  search:'<circle cx="11" cy="11" r="6.5"/><path d="M16 16l5 5"/>',
  bell:'<path d="M6 17v-5a6 6 0 0112 0v5l2 3H4z"/><path d="M9.5 20a2.5 2.5 0 005 0"/>',
  menu:'<path d="M3 6h18M3 12h18M3 18h18"/>',
  down:'<path d="M6 9l6 6 6-6"/>',
  right:'<path d="M9 6l6 6-6 6"/>',
  arrow:'<path d="M4 12h16M14 6l6 6-6 6"/>',
  close:'<path d="M5 5l14 14M19 5L5 19"/>',
  plus:'<path d="M12 5v14M5 12h14"/>',
  download:'<path d="M12 3v12M7 11l5 5 5-5M4 21h16"/>',
  refresh:'<path d="M20 12a8 8 0 10-2.5 5.8M20 4v6h-6"/>',
  filter:'<path d="M3 5h18l-7 8v6l-4 2v-8z"/>',
  user:'<circle cx="12" cy="8" r="4"/><path d="M4 21c0-4 3.6-6 8-6s8 2 8 6"/>',
  logout:'<path d="M10 4H4v16h6M15 8l4 4-4 4M9 12h10"/>',
  info:'<circle cx="12" cy="12" r="9"/><path d="M12 11v6M12 7.5v.5"/>',
  sun:'<circle cx="12" cy="12" r="4"/><path d="M12 2v2M12 20v2M2 12h2M20 12h2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M19.1 4.9l-1.4 1.4M6.3 17.7l-1.4 1.4"/>',
  moon:'<path d="M20 14.5A8.5 8.5 0 019.5 4 8.5 8.5 0 1020 14.5z"/>',
  layout:'<rect x="3" y="3" width="18" height="18" rx="2"/><path d="M3 9h18M9 21V9"/>',
  play:'<path d="M7 4l13 8-13 8z"/>',
  edit:'<path d="M4 20h4L20 8l-4-4L4 16z"/><path d="M14 6l4 4"/>',
  trash:'<path d="M4 7h16M9 7V4h6v3M6 7l1 14h10l1-14"/>',
  warn:'<path d="M12 3l10 18H2z"/><path d="M12 9v6M12 18v.5"/>',
  link:'<path d="M10 14a4 4 0 005.7 0l3-3a4 4 0 10-5.7-5.7l-1.5 1.5"/><path d="M14 10a4 4 0 00-5.7 0l-3 3a4 4 0 105.7 5.7l1.5-1.5"/>',
  layers:'<path d="M12 3l9 5-9 5-9-5z"/><path d="M3 13l9 5 9-5M3 17l9 5 9-5"/>',
  book:'<path d="M4 4h6a3 3 0 013 3v13a3 3 0 00-3-3H4z"/><path d="M20 4h-6a3 3 0 00-3 3v13a3 3 0 013-3h6z"/>',
  target:'<circle cx="12" cy="12" r="9"/><circle cx="12" cy="12" r="5"/><circle cx="12" cy="12" r="1"/>',
  upload:'<path d="M12 21V9M7 13l5-5 5 5M4 3h16"/>',
  copy:'<rect x="8" y="8" width="12" height="12" rx="2"/><path d="M16 8V6a2 2 0 00-2-2H6a2 2 0 00-2 2v8a2 2 0 002 2h2"/>'
};
function icon(name, size=16, cls=''){
  const p = ICONS[name]; if(!p) return '';
  return `<svg class="ico ${cls}" width="${size}" height="${size}" viewBox="0 0 24 24" fill="none"
    stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">${p}</svg>`;
}
const $ = (s, el=document)=>el.querySelector(s);
const $$ = (s, el=document)=>Array.from(el.querySelectorAll(s));

/* ------------------------------ state ------------------------------ */
const state = {
  route: 'dashboard',
  collapsed: false,
  sidebarLight: false,
  compact: false,
  userMenu: false,
  catalog: { q:'', cat:'all', selected:null },
  lineage: { selected:'dws:0', direction:'up', field:true, layer:'all', q:'' },
  ai: { task:'t1', tab:'queue' },
  meta: { type:'TABLE', ds:'his', schema:'ods', table:null },
  sys: { tab:'dict', dictType:'asset_type', q:'' },
  quality: { range:'7' },
  range: '7'
};
const saved = (()=>{ try{ return JSON.parse(localStorage.getItem('dam-ui')||'{}'); }catch(e){ return {}; } })();
if(typeof saved.light === 'boolean') state.sidebarLight = saved.light;
if(typeof saved.compact === 'boolean') state.compact = saved.compact;
if(typeof saved.collapsed === 'boolean') state.collapsed = saved.collapsed;

const NAV = [
  { group:'总览', items:[ {key:'dashboard', label:'总览', icon:'grid'} ] },
  { group:'DAM · 数据资产', items:[
    {key:'catalog', label:'资产目录', icon:'folder'},
    {key:'metadata', label:'元数据管理', icon:'db'},
    {key:'data-map', label:'数据地图', icon:'layers'},
    {key:'asset360', label:'资产 360', icon:'target'},
    {key:'mdm', label:'主数据管理', icon:'db'},
    {key:'storage', label:'存储与计算', icon:'layers'},
    {key:'contract', label:'数据契约', icon:'shield'}
  ]},
  { group:'DGP · 数据治理', items:[
    {key:'standard', label:'数据标准', icon:'doc'},
    {key:'quality', label:'数据质量', icon:'check'},
    {key:'security', label:'安全管控', icon:'shield'},
    {key:'lifecycle', label:'数据生命周期', icon:'clock'},
    {key:'lineage', label:'数据血缘', icon:'lineage'}
  ]},
  { group:'DPM · 平台管理', items:[
    {key:'portal', label:'平台门户', icon:'grid'},
    {key:'system', label:'系统管理', icon:'gear'},
    {key:'task-center', label:'任务中心', icon:'check'},
    {key:'scheduler', label:'调度中心', icon:'clock'},
    {key:'ops', label:'运维中心', icon:'warn'},
    {key:'observability', label:'可观测', icon:'target'},
    {key:'tickets', label:'工单中心', icon:'ticket'},
    {key:'settings', label:'系统设置', icon:'gear'}
  ]},
  { group:'DAP · 数据集成', items:[
    {key:'integration', label:'数据集成', icon:'link'}
  ]},
  { group:'DPP · 数据开发', items:[
    {key:'develop', label:'数据开发', icon:'play'},
    {key:'models', label:'模型管理', icon:'model'}
  ]},
  { group:'DSP · 数据服务', items:[
    {key:'service', label:'数据服务', icon:'link'}
  ]},
  { group:'DAN · 数据分析', items:[
    {key:'metrics', label:'指标中心', icon:'target'},
    {key:'reports', label:'报表分析', icon:'doc'},
    {key:'dashboards', label:'看板', icon:'layout'}
  ]},
  { group:'DAPP · 数据应用', items:[
    {key:'app-studio', label:'应用工坊', icon:'play'},
    {key:'app-market', label:'数据市场', icon:'spark'}
  ]},
  { group:'AI · 智能能力', items:[
    {key:'ai', label:'AI 工作台', icon:'spark', tag:'New'},
    {key:'prompts', label:'Prompt 模板', icon:'doc'},
    {key:'knowledge', label:'知识中心', icon:'book'},
    {key:'ai-eval', label:'AI 评测', icon:'check'}
  ]}
];
const TITLES = {
  dashboard:'总览', catalog:'资产目录', metadata:'元数据管理', 'data-map':'数据地图', 'asset360':'资产 360',
  mdm:'主数据管理', storage:'存储与计算', contract:'数据契约', standard:'数据标准', quality:'数据质量',
  security:'安全管控', lifecycle:'数据生命周期', lineage:'数据血缘', portal:'平台门户', system:'系统管理',
  'task-center':'任务中心', scheduler:'调度中心', ops:'运维中心', observability:'可观测', tickets:'工单中心',
  settings:'系统设置', integration:'数据集成', develop:'数据开发', models:'模型管理', service:'数据服务',
  metrics:'指标中心', reports:'报表分析', dashboards:'看板', 'app-studio':'应用工坊', 'app-market':'数据市场',
  ai:'AI 工作台', prompts:'Prompt 模板', knowledge:'知识中心', 'ai-eval':'AI 评测', design:'设计规范'
};
const CRUMB = {
  dashboard:'总览', catalog:'DAM · 数据资产', metadata:'DAM · 数据资产', 'data-map':'DAM · 数据资产',
  'asset360':'DAM · 数据资产', mdm:'DAM · 数据资产', storage:'DAM · 数据资产', contract:'DAM · 数据资产',
  standard:'DGP · 数据治理', quality:'DGP · 数据治理', security:'DGP · 数据治理', lifecycle:'DGP · 数据治理', lineage:'DGP · 数据治理',
  portal:'DPM · 平台管理', system:'DPM · 平台管理', 'task-center':'DPM · 平台管理', scheduler:'DPM · 平台管理',
  ops:'DPM · 平台管理', observability:'DPM · 平台管理', tickets:'DPM · 平台管理', settings:'DPM · 平台管理',
  integration:'DAP · 数据集成', develop:'DPP · 数据开发', models:'DPP · 数据开发', service:'DSP · 数据服务',
  metrics:'DAN · 数据分析', reports:'DAN · 数据分析', dashboards:'DAN · 数据分析',
  'app-studio':'DAPP · 数据应用', 'app-market':'DAPP · 数据应用', ai:'AI · 智能能力', prompts:'AI · 智能能力',
  knowledge:'AI · 智能能力', 'ai-eval':'AI · 智能能力', design:'原型'
};
const EXTRA_PAGES = {
  "data-map": {
    "badge": "DAM",
    "title": "数据地图",
    "sub": "按主题域、分层、血缘关系查看资产全景",
    "service": "asset-catalog",
    "kpis": [
      {
        "label": "资产节点",
        "val": "1,286",
        "delta": "+12.4%",
        "note": "较上周",
        "color": "#2563EB",
        "bg": "#EFF6FF",
        "ic": "folder",
        "spark": [
          3,
          5,
          4,
          7,
          6,
          9,
          8,
          11
        ]
      },
      {
        "label": "关系边",
        "val": "3,482",
        "delta": "+8.6%",
        "note": "已发现",
        "color": "#0D9488",
        "bg": "#F0FDFA",
        "ic": "lineage",
        "spark": [
          4,
          4,
          6,
          7,
          8,
          9,
          9,
          10
        ]
      },
      {
        "label": "自动发现",
        "val": "78.0%",
        "delta": "+4.2pp",
        "note": "覆盖率",
        "color": "#16A34A",
        "bg": "#F0FDF4",
        "ic": "check",
        "spark": [
          7,
          6,
          8,
          7,
          9,
          8,
          10,
          9
        ]
      },
      {
        "label": "孤立资产",
        "val": "42",
        "delta": "待补全",
        "note": "需处理",
        "color": "#D97706",
        "bg": "#FFFBEB",
        "ic": "warn",
        "spark": [
          5,
          6,
          5,
          7,
          8,
          7,
          9,
          8
        ]
      }
    ],
    "tabs": [
      "主题域",
      "数仓分层",
      "资产类型"
    ],
    "table": {
      "head": [
        "资产",
        "编码",
        "分层",
        "主题域",
        "状态",
        "更新时间"
      ],
      "rows": [
        [
          {
            "text": "门诊工作量报表",
            "color": "#2563EB"
          },
          "RPT-OP-001",
          "ADS",
          "运营管理",
          {
            "text": "已发布",
            "color": "green"
          },
          "2026-11-02 09:21"
        ],
        [
          {
            "text": "患者主索引",
            "color": "green"
          },
          "AST-0001",
          "DWD",
          "患者服务",
          {
            "text": "已发布",
            "color": "green"
          },
          "2026-10-30 14:02"
        ],
        [
          {
            "text": "就诊记录",
            "color": "green"
          },
          "AST-0002",
          "DWD",
          "临床诊疗",
          {
            "text": "已发布",
            "color": "green"
          },
          "2026-10-30 11:20"
        ],
        [
          {
            "text": "住院费用明细",
            "color": "green"
          },
          "AST-0003",
          "DWD",
          "财务结算",
          {
            "text": "待发布",
            "color": "amber"
          },
          "2026-10-29 17:40"
        ],
        [
          {
            "text": "药品目录",
            "color": "green"
          },
          "AST-0004",
          "DIM",
          "临床诊疗",
          {
            "text": "已发布",
            "color": "green"
          },
          "2026-10-29 10:12"
        ]
      ]
    },
    "cap": [
      "资产节点",
      "关系边",
      "主题域",
      "分层",
      "血缘布局",
      "自动发现"
    ],
    "kind": "map",
    "insight": "AI 已发现 3 条未登记血缘，涉及门诊工作量报表。",
    "cards": []
  },
  "asset360": {
    "badge": "DAM",
    "title": "资产 360",
    "sub": "一个资产的全景：目录、血缘、质量、使用与成本",
    "service": "asset-catalog",
    "kpis": [
      {
        "label": "资产评分",
        "val": "4.6",
        "delta": "+0.2",
        "note": "较上月",
        "color": "#2563EB",
        "bg": "#EFF6FF",
        "ic": "target",
        "spark": [
          3,
          5,
          4,
          7,
          6,
          9,
          8,
          11
        ]
      },
      {
        "label": "质量分",
        "val": "96.4",
        "delta": "+1.8pp",
        "note": "通过率",
        "color": "#16A34A",
        "bg": "#F0FDF4",
        "ic": "check",
        "spark": [
          7,
          6,
          8,
          7,
          9,
          8,
          10,
          9
        ]
      },
      {
        "label": "血缘覆盖",
        "val": "78.0%",
        "delta": "+4.2pp",
        "note": "字段级",
        "color": "#0D9488",
        "bg": "#F0FDFA",
        "ic": "lineage",
        "spark": [
          4,
          4,
          6,
          7,
          8,
          9,
          9,
          10
        ]
      },
      {
        "label": "近 30 天访问",
        "val": "1,204",
        "delta": "+18%",
        "note": "使用次数",
        "color": "#7C3AED",
        "bg": "#F5F3FF",
        "ic": "eye",
        "spark": [
          2,
          4,
          5,
          7,
          8,
          8,
          9,
          10
        ]
      }
    ],
    "tabs": [
      "全景",
      "血缘",
      "质量",
      "使用与成本"
    ],
    "table": {
      "head": [
        "维度",
        "内容",
        "状态",
        "操作"
      ],
      "rows": [
        [
          {
            "text": "数据质量",
            "color": "green"
          },
          "96.4 分 · 5 条规则通过",
          {
            "text": "正常",
            "color": "green"
          },
          "查看"
        ],
        [
          {
            "text": "血缘关系",
            "color": "green"
          },
          "上游 2 张表 / 下游 3 张报表",
          {
            "text": "正常",
            "color": "green"
          },
          "查看"
        ],
        [
          {
            "text": "访问热度",
            "color": "green"
          },
          "近 30 天 1,204 次",
          {
            "text": "活跃",
            "color": "green"
          },
          "查看"
        ],
        [
          {
            "text": "存储成本",
            "color": "green"
          },
          "本月 2,860 元",
          {
            "text": "可控",
            "color": "green"
          },
          "查看"
        ]
      ]
    },
    "cap": [
      "资产总览",
      "血缘展开",
      "质量分",
      "使用分析",
      "成本分析",
      "评分趋势"
    ],
    "kind": "cards",
    "insight": "字段级血缘覆盖率为 78%，建议补充 12 个字段映射。",
    "cards": [
      {
        "title": "资产总分",
        "value": "4.6 / 5",
        "sub": "质量 96.4 · 使用 1,204",
        "color": "#2563EB",
        "bg": "#EFF6FF",
        "icon": "target"
      },
      {
        "title": "血缘覆盖",
        "value": "78%",
        "sub": "字段级 64%",
        "color": "#0D9488",
        "bg": "#F0FDFA",
        "icon": "lineage"
      },
      {
        "title": "质量通过率",
        "value": "96.4%",
        "sub": "5 条规则",
        "color": "#16A34A",
        "bg": "#F0FDF4",
        "icon": "check"
      },
      {
        "title": "存储成本",
        "value": "¥2,860",
        "sub": "本月累计",
        "color": "#D97706",
        "bg": "#FFFBEB",
        "icon": "db"
      }
    ]
  },
  "mdm": {
    "badge": "DAM",
    "title": "主数据管理",
    "sub": "主数据域、实体、黄金记录、匹配合并与分发",
    "service": "asset-mdm",
    "kpis": [
      {
        "label": "主数据域",
        "val": "6",
        "delta": "+1",
        "note": "新增",
        "color": "#2563EB",
        "bg": "#EFF6FF",
        "ic": "db",
        "spark": [
          3,
          5,
          4,
          7,
          6,
          9,
          8,
          11
        ]
      },
      {
        "label": "实体模型",
        "val": "24",
        "delta": "+2",
        "note": "已发布",
        "color": "#0D9488",
        "bg": "#F0FDFA",
        "ic": "model",
        "spark": [
          4,
          4,
          6,
          7,
          8,
          9,
          9,
          10
        ]
      },
      {
        "label": "黄金记录",
        "val": "8,420",
        "delta": "+312",
        "note": "本周",
        "color": "#16A34A",
        "bg": "#F0FDF4",
        "ic": "check",
        "spark": [
          7,
          6,
          8,
          7,
          9,
          8,
          10,
          9
        ]
      },
      {
        "label": "待复核",
        "val": "37",
        "delta": "+5",
        "note": "需处理",
        "color": "#D97706",
        "bg": "#FFFBEB",
        "ic": "warn",
        "spark": [
          5,
          6,
          5,
          7,
          8,
          7,
          9,
          8
        ]
      }
    ],
    "tabs": [
      "主数据域",
      "实体模型",
      "匹配规则",
      "分发记录"
    ],
    "table": {
      "head": [
        "实体",
        "主数据域",
        "黄金记录",
        "质量分",
        "状态",
        "更新时间"
      ],
      "rows": [
        [
          {
            "text": "患者主索引",
            "color": "green"
          },
          "患者服务",
          "4,286",
          {
            "text": "98.2",
            "color": "green"
          },
          {
            "text": "已发布",
            "color": "green"
          },
          "2026-11-02 09:12"
        ],
        [
          {
            "text": "医师主数据",
            "color": "green"
          },
          "组织人员",
          "1,024",
          {
            "text": "96.8",
            "color": "green"
          },
          {
            "text": "已发布",
            "color": "green"
          },
          "2026-11-01 16:40"
        ],
        [
          {
            "text": "机构主数据",
            "color": "green"
          },
          "组织人员",
          "168",
          {
            "text": "94.5",
            "color": "amber"
          },
          {
            "text": "待复核",
            "color": "amber"
          },
          "2026-11-01 10:22"
        ],
        [
          {
            "text": "药品主数据",
            "color": "green"
          },
          "临床诊疗",
          "2,942",
          {
            "text": "99.1",
            "color": "green"
          },
          {
            "text": "已发布",
            "color": "green"
          },
          "2026-10-30 15:08"
        ]
      ]
    },
    "cap": [
      "主数据域",
      "实体模型",
      "主数据接入",
      "匹配与合并",
      "黄金记录",
      "主数据分发",
      "主数据质量",
      "主数据版本"
    ],
    "kind": "table",
    "insight": "",
    "cards": []
  },
  "storage": {
    "badge": "DAM",
    "title": "存储与计算",
    "sub": "存储资源、湖仓表、分区治理与配额",
    "service": "asset-storage",
    "kpis": [
      {
        "label": "存储容量",
        "val": "42 TB",
        "delta": "+6 TB",
        "note": "总容量",
        "color": "#2563EB",
        "bg": "#EFF6FF",
        "ic": "db",
        "spark": [
          3,
          5,
          4,
          7,
          6,
          9,
          8,
          11
        ]
      },
      {
        "label": "已用容量",
        "val": "28 TB",
        "delta": "66.7%",
        "note": "使用率",
        "color": "#0D9488",
        "bg": "#F0FDFA",
        "ic": "layers",
        "spark": [
          4,
          4,
          6,
          7,
          8,
          9,
          9,
          10
        ]
      },
      {
        "label": "湖仓表",
        "val": "86",
        "delta": "+8",
        "note": "本月新增",
        "color": "#16A34A",
        "bg": "#F0FDF4",
        "ic": "model",
        "spark": [
          7,
          6,
          8,
          7,
          9,
          8,
          10,
          9
        ]
      },
      {
        "label": "小文件",
        "val": "12.4k",
        "delta": "待治理",
        "note": "较上周",
        "color": "#D97706",
        "bg": "#FFFBEB",
        "ic": "warn",
        "spark": [
          5,
          6,
          5,
          7,
          8,
          7,
          9,
          8
        ]
      }
    ],
    "tabs": [
      "存储资源",
      "湖仓表",
      "小文件治理",
      "配额"
    ],
    "table": {
      "head": [
        "资源 / 表",
        "类型",
        "容量 / 行数",
        "使用率",
        "状态",
        "更新时间"
      ],
      "rows": [
        [
          {
            "text": "HIS 生产库",
            "color": "green"
          },
          "HDFS",
          "12 TB",
          {
            "text": "71%",
            "color": "amber"
          },
          {
            "text": "运行中",
            "color": "green"
          },
          "2026-11-02 08:40"
        ],
        [
          {
            "text": "LIS 检验库",
            "color": "green"
          },
          "S3",
          "3 TB",
          {
            "text": "42%",
            "color": "green"
          },
          {
            "text": "运行中",
            "color": "green"
          },
          "2026-11-02 08:40"
        ],
        [
          {
            "text": "dwd_visit_fee_detail",
            "color": "green"
          },
          "DWD 表",
          "8,420 万行",
          {
            "text": "正常",
            "color": "green"
          },
          {
            "text": "已发布",
            "color": "green"
          },
          "2026-11-01 17:22"
        ],
        [
          {
            "text": "ads_outpatient_workload",
            "color": "green"
          },
          "ADS 表",
          "12 万行",
          {
            "text": "正常",
            "color": "green"
          },
          {
            "text": "已发布",
            "color": "green"
          },
          "2026-11-01 17:22"
        ]
      ]
    },
    "cap": [
      "存储资源",
      "计算资源",
      "湖仓表",
      "分区管理",
      "小文件治理",
      "冷热分层",
      "资源配额"
    ],
    "kind": "table",
    "insight": "",
    "cards": []
  },
  "contract": {
    "badge": "DAM",
    "title": "数据契约",
    "sub": "契约定义、版本、发布、归档与字段校验",
    "service": "asset-catalog",
    "kpis": [
      {
        "label": "数据契约",
        "val": "36",
        "delta": "+4",
        "note": "已发布",
        "color": "#2563EB",
        "bg": "#EFF6FF",
        "ic": "doc",
        "spark": [
          3,
          5,
          4,
          7,
          6,
          9,
          8,
          11
        ]
      },
      {
        "label": "字段校验",
        "val": "1,248",
        "delta": "+86",
        "note": "规则数",
        "color": "#0D9488",
        "bg": "#F0FDFA",
        "ic": "check",
        "spark": [
          4,
          4,
          6,
          7,
          8,
          9,
          9,
          10
        ]
      },
      {
        "label": "校验通过率",
        "val": "98.6%",
        "delta": "+0.4pp",
        "note": "本周",
        "color": "#16A34A",
        "bg": "#F0FDF4",
        "ic": "target",
        "spark": [
          7,
          6,
          8,
          7,
          9,
          8,
          10,
          9
        ]
      },
      {
        "label": "待处理违规",
        "val": "7",
        "delta": "+2",
        "note": "需确认",
        "color": "#D97706",
        "bg": "#FFFBEB",
        "ic": "warn",
        "spark": [
          5,
          6,
          5,
          7,
          8,
          7,
          9,
          8
        ]
      }
    ],
    "tabs": [
      "契约定义",
      "版本记录",
      "字段校验",
      "违规记录"
    ],
    "table": {
      "head": [
        "契约",
        "接口/表",
        "版本",
        "状态",
        "负责人",
        "更新时间"
      ],
      "rows": [
        [
          {
            "text": "患者主索引查询契约",
            "color": "green"
          },
          "patient.master.query",
          "v2.1",
          {
            "text": "已发布",
            "color": "green"
          },
          "王管家",
          "2026-11-02 09:05"
        ],
        [
          {
            "text": "就诊记录同步契约",
            "color": "green"
          },
          "visit.record.sync",
          "v1.8",
          {
            "text": "已发布",
            "color": "green"
          },
          "林晓",
          "2026-11-01 16:30"
        ],
        [
          {
            "text": "费用明细共享契约",
            "color": "green"
          },
          "fee.detail.share",
          "v1.2",
          {
            "text": "待发布",
            "color": "green"
          },
          "陈志远",
          "2026-10-31 11:20"
        ],
        [
          {
            "text": "检验结果交换契约",
            "color": "green"
          },
          "lis.result.exchange",
          "v1.0",
          {
            "text": "草稿",
            "color": "gray"
          },
          "林晓",
          "2026-10-30 14:42"
        ]
      ]
    },
    "cap": [
      "契约定义",
      "版本",
      "发布",
      "归档",
      "字段必填校验",
      "类型/长度校验",
      "枚举校验",
      "正则校验"
    ],
    "kind": "table",
    "insight": "",
    "cards": []
  },
  "standard": {
    "badge": "DGP",
    "title": "数据标准",
    "sub": "数据标准、数据元、码表、命名规范与版本管理",
    "service": "governance-standard",
    "kpis": [
      {
        "label": "标准码表",
        "val": "128",
        "delta": "+12",
        "note": "本月",
        "color": "#2563EB",
        "bg": "#EFF6FF",
        "ic": "doc",
        "spark": [
          3,
          5,
          4,
          7,
          6,
          9,
          8,
          11
        ]
      },
      {
        "label": "标准值",
        "val": "3,420",
        "delta": "+186",
        "note": "已维护",
        "color": "#0D9488",
        "bg": "#F0FDFA",
        "ic": "book",
        "spark": [
          4,
          4,
          6,
          7,
          8,
          9,
          9,
          10
        ]
      },
      {
        "label": "命名规范",
        "val": "18",
        "delta": "+2",
        "note": "规则数",
        "color": "#16A34A",
        "bg": "#F0FDF4",
        "ic": "check",
        "spark": [
          7,
          6,
          8,
          7,
          9,
          8,
          10,
          9
        ]
      },
      {
        "label": "自动落标",
        "val": "96.2%",
        "delta": "+1.6pp",
        "note": "覆盖率",
        "color": "#D97706",
        "bg": "#FFFBEB",
        "ic": "target",
        "spark": [
          5,
          6,
          5,
          7,
          8,
          7,
          9,
          8
        ]
      }
    ],
    "tabs": [
      "标准码表",
      "码值",
      "数据元",
      "命名规范"
    ],
    "table": {
      "head": [
        "名称",
        "编码",
        "类型",
        "版本",
        "状态",
        "更新时间"
      ],
      "rows": [
        [
          {
            "text": "性别代码",
            "color": "green"
          },
          "STD-GENDER",
          "码表",
          "v2.0",
          {
            "text": "已发布",
            "color": "green"
          },
          "2026-11-01 10:20"
        ],
        [
          {
            "text": "就诊类型",
            "color": "green"
          },
          "STD-VISIT-TYPE",
          "码表",
          "v1.4",
          {
            "text": "已发布",
            "color": "green"
          },
          "2026-10-30 16:02"
        ],
        [
          {
            "text": "患者姓名",
            "color": "green"
          },
          "DE-PATIENT-NAME",
          "数据元",
          "v1.2",
          {
            "text": "已发布",
            "color": "green"
          },
          "2026-10-29 09:31"
        ],
        [
          {
            "text": "费用金额",
            "color": "green"
          },
          "DE-FEE-AMOUNT",
          "数据元",
          "v1.1",
          {
            "text": "待发布",
            "color": "amber"
          },
          "2026-10-28 17:40"
        ],
        [
          {
            "text": "表命名规范",
            "color": "green"
          },
          "NAMING-TABLE",
          "命名规范",
          "v1.0",
          {
            "text": "已发布",
            "color": "green"
          },
          "2026-10-27 11:12"
        ]
      ]
    },
    "cap": [
      "标准分类",
      "标准定义",
      "数据元",
      "码表",
      "命名规范",
      "版本差异",
      "回滚",
      "审批发布"
    ],
    "kind": "table",
    "insight": "",
    "cards": []
  },
  "security": {
    "badge": "DGP",
    "title": "安全管控",
    "sub": "分类分级、敏感识别、脱敏、行列权限与访问审批",
    "service": "governance-security",
    "kpis": [
      {
        "label": "敏感字段",
        "val": "318",
        "delta": "+12",
        "note": "待定级",
        "color": "#2563EB",
        "bg": "#EFF6FF",
        "ic": "shield",
        "spark": [
          3,
          5,
          4,
          7,
          6,
          9,
          8,
          11
        ]
      },
      {
        "label": "脱敏规则",
        "val": "42",
        "delta": "+6",
        "note": "已启用",
        "color": "#0D9488",
        "bg": "#F0FDFA",
        "ic": "check",
        "spark": [
          4,
          4,
          6,
          7,
          8,
          9,
          9,
          10
        ]
      },
      {
        "label": "行级策略",
        "val": "18",
        "delta": "+3",
        "note": "策略数",
        "color": "#16A34A",
        "bg": "#F0FDF4",
        "ic": "target",
        "spark": [
          7,
          6,
          8,
          7,
          9,
          8,
          10,
          9
        ]
      },
      {
        "label": "待审批",
        "val": "5",
        "delta": "+2",
        "note": "访问申请",
        "color": "#D97706",
        "bg": "#FFFBEB",
        "ic": "ticket",
        "spark": [
          5,
          6,
          5,
          7,
          8,
          7,
          9,
          8
        ]
      }
    ],
    "tabs": [
      "敏感识别",
      "脱敏规则",
      "行级权限",
      "列级权限",
      "访问申请"
    ],
    "table": {
      "head": [
        "对象",
        "敏感类型",
        "级别",
        "策略",
        "状态",
        "更新时间"
      ],
      "rows": [
        [
          {
            "text": "患者手机号",
            "color": "green"
          },
          "个人信息",
          "L3",
          {
            "text": "脱敏",
            "color": "green"
          },
          {
            "text": "无权限",
            "color": "gray"
          },
          "2026-11-02 09:10"
        ],
        [
          {
            "text": "身份证号",
            "color": "green"
          },
          "个人信息",
          "L3",
          {
            "text": "脱敏",
            "color": "green"
          },
          {
            "text": "无权限",
            "color": "gray"
          },
          "2026-11-02 09:10"
        ],
        [
          {
            "text": "门诊费用",
            "color": "green"
          },
          "财务数据",
          "L2",
          {
            "text": "行级",
            "color": "green"
          },
          {
            "text": "待审批",
            "color": "amber"
          },
          "2026-11-01 15:30"
        ],
        [
          {
            "text": "住院诊断",
            "color": "green"
          },
          "健康医疗",
          "L3",
          {
            "text": "列级",
            "color": "green"
          },
          {
            "text": "已授权",
            "color": "green"
          },
          "2026-10-31 10:20"
        ]
      ]
    },
    "cap": [
      "敏感规则",
      "自动分类分级",
      "敏感数据扫描",
      "脱敏规则",
      "行级权限",
      "列级权限",
      "访问申请",
      "审批",
      "审计"
    ],
    "kind": "table",
    "insight": "",
    "cards": []
  },
  "lifecycle": {
    "badge": "DGP",
    "title": "数据生命周期",
    "sub": "保留策略、冷热分层、归档、销毁与成本分析",
    "service": "governance-lifecycle",
    "kpis": [
      {
        "label": "生命周期策略",
        "val": "16",
        "delta": "+2",
        "note": "已启用",
        "color": "#2563EB",
        "bg": "#EFF6FF",
        "ic": "clock",
        "spark": [
          3,
          5,
          4,
          7,
          6,
          9,
          8,
          11
        ]
      },
      {
        "label": "已归档",
        "val": "2.4 TB",
        "delta": "+0.6 TB",
        "note": "本月",
        "color": "#0D9488",
        "bg": "#F0FDFA",
        "ic": "layers",
        "spark": [
          4,
          4,
          6,
          7,
          8,
          9,
          9,
          10
        ]
      },
      {
        "label": "待销毁",
        "val": "8",
        "delta": "+3",
        "note": "需审批",
        "color": "#16A34A",
        "bg": "#F0FDF4",
        "ic": "warn",
        "spark": [
          7,
          6,
          8,
          7,
          9,
          8,
          10,
          9
        ]
      },
      {
        "label": "本月节省",
        "val": "18.2%",
        "delta": "+3.4pp",
        "note": "存储成本",
        "color": "#D97706",
        "bg": "#FFFBEB",
        "ic": "target",
        "spark": [
          5,
          6,
          5,
          7,
          8,
          7,
          9,
          8
        ]
      }
    ],
    "tabs": [
      "保留策略",
      "冷热分层",
      "归档",
      "销毁",
      "成本"
    ],
    "table": {
      "head": [
        "策略 / 资产",
        "类型",
        "保留期",
        "动作",
        "状态",
        "更新时间"
      ],
      "rows": [
        [
          {
            "text": "门诊贴源层",
            "color": "green"
          },
          "保留策略",
          "180 天",
          {
            "text": "冷热分层",
            "color": "green"
          },
          {
            "text": "启用",
            "color": "green"
          },
          "2026-11-01 10:00"
        ],
        [
          {
            "text": "患者主索引",
            "color": "green"
          },
          "归档策略",
          "长期",
          {
            "text": "归档",
            "color": "green"
          },
          {
            "text": "运行中",
            "color": "green"
          },
          "2026-10-30 16:20"
        ],
        [
          {
            "text": "测试数据",
            "color": "green"
          },
          "销毁策略",
          "30 天",
          {
            "text": "销毁",
            "color": "green"
          },
          {
            "text": "待审批",
            "color": "amber"
          },
          "2026-10-29 11:10"
        ],
        [
          {
            "text": "费用明细",
            "color": "green"
          },
          "成本策略",
          "—",
          {
            "text": "成本预测",
            "color": "green"
          },
          {
            "text": "启用",
            "color": "green"
          },
          "2026-10-28 09:30"
        ]
      ]
    },
    "cap": [
      "保留策略",
      "冷热分层",
      "归档",
      "销毁",
      "执行记录",
      "成本分析",
      "成本预测"
    ],
    "kind": "table",
    "insight": "",
    "cards": []
  },
  "portal": {
    "badge": "DPM",
    "title": "平台门户",
    "sub": "统一门户、菜单、待办、公告与快捷入口",
    "service": "platform-portal",
    "kpis": [
      {
        "label": "菜单入口",
        "val": "86",
        "delta": "+6",
        "note": "已启用",
        "color": "#2563EB",
        "bg": "#EFF6FF",
        "ic": "grid",
        "spark": [
          3,
          5,
          4,
          7,
          6,
          9,
          8,
          11
        ]
      },
      {
        "label": "待办",
        "val": "12",
        "delta": "+4",
        "note": "需处理",
        "color": "#0D9488",
        "bg": "#F0FDFA",
        "ic": "check",
        "spark": [
          4,
          4,
          6,
          7,
          8,
          9,
          9,
          10
        ]
      },
      {
        "label": "在线用户",
        "val": "48",
        "delta": "+8",
        "note": "当前",
        "color": "#16A34A",
        "bg": "#F0FDF4",
        "ic": "user",
        "spark": [
          7,
          6,
          8,
          7,
          9,
          8,
          10,
          9
        ]
      },
      {
        "label": "公告",
        "val": "5",
        "delta": "+1",
        "note": "本周",
        "color": "#D97706",
        "bg": "#FFFBEB",
        "ic": "bell",
        "spark": [
          5,
          6,
          5,
          7,
          8,
          7,
          9,
          8
        ]
      }
    ],
    "tabs": [
      "门户首页",
      "待办中心",
      "公告"
    ],
    "table": {
      "head": [
        "待办",
        "来源",
        "优先级",
        "状态",
        "截止时间"
      ],
      "rows": [
        [
          {
            "text": "质量规则待复核",
            "color": "green"
          },
          "数据质量",
          {
            "text": "高",
            "color": "red"
          },
          {
            "text": "待处理",
            "color": "amber"
          },
          "2026-11-03"
        ],
        [
          {
            "text": "敏感字段待定级",
            "color": "green"
          },
          "数据安全",
          {
            "text": "中",
            "color": "amber"
          },
          {
            "text": "待处理",
            "color": "amber"
          },
          "2026-11-04"
        ],
        [
          {
            "text": "报表口径待确认",
            "color": "green"
          },
          "报表分析",
          {
            "text": "高",
            "color": "red"
          },
          {
            "text": "进行中",
            "color": "blue"
          },
          "2026-11-03"
        ],
        [
          {
            "text": "数据源同步失败",
            "color": "green"
          },
          "数据集成",
          {
            "text": "高",
            "color": "red"
          },
          {
            "text": "已处理",
            "color": "green"
          },
          "2026-11-02"
        ]
      ]
    },
    "cap": [
      "门户首页",
      "菜单",
      "待办",
      "公告",
      "快捷入口",
      "个人中心"
    ],
    "kind": "table",
    "insight": "",
    "cards": []
  },
  "system": {
    "badge": "DPM",
    "title": "系统管理",
    "sub": "租户、用户、组织、参数与通知",
    "service": "platform-system",
    "kpis": [
      {
        "label": "租户",
        "val": "3",
        "delta": "+1",
        "note": "启用",
        "color": "#2563EB",
        "bg": "#EFF6FF",
        "ic": "grid",
        "spark": [
          3,
          5,
          4,
          7,
          6,
          9,
          8,
          11
        ]
      },
      {
        "label": "用户",
        "val": "86",
        "delta": "+8",
        "note": "活跃",
        "color": "#0D9488",
        "bg": "#F0FDFA",
        "ic": "user",
        "spark": [
          4,
          4,
          6,
          7,
          8,
          9,
          9,
          10
        ]
      },
      {
        "label": "组织",
        "val": "12",
        "delta": "+2",
        "note": "部门",
        "color": "#16A34A",
        "bg": "#F0FDF4",
        "ic": "layers",
        "spark": [
          7,
          6,
          8,
          7,
          9,
          8,
          10,
          9
        ]
      },
      {
        "label": "参数",
        "val": "48",
        "delta": "+6",
        "note": "已配置",
        "color": "#D97706",
        "bg": "#FFFBEB",
        "ic": "gear",
        "spark": [
          5,
          6,
          5,
          7,
          8,
          7,
          9,
          8
        ]
      }
    ],
    "tabs": [
      "租户",
      "用户",
      "组织",
      "参数",
      "通知"
    ],
    "table": {
      "head": [
        "对象",
        "编码",
        "类型",
        "状态",
        "负责人",
        "更新时间"
      ],
      "rows": [
        [
          {
            "text": "广州市一院",
            "color": "green"
          },
          "TENANT-GZ",
          "租户",
          {
            "text": "启用",
            "color": "green"
          },
          "陈志远",
          "2026-11-02 09:00"
        ],
        [
          {
            "text": "信息中心",
            "color": "green"
          },
          "ORG-IT",
          "组织",
          {
            "text": "启用",
            "color": "green"
          },
          "陈志远",
          "2026-11-01 14:20"
        ],
        [
          {
            "text": "管理员",
            "color": "green"
          },
          "admin",
          "用户",
          {
            "text": "启用",
            "color": "green"
          },
          "陈志远",
          "2026-10-30 10:12"
        ],
        [
          {
            "text": "数据源保留天数",
            "color": "green"
          },
          "retention.days",
          "参数",
          {
            "text": "生效",
            "color": "green"
          },
          "系统",
          "2026-10-29 17:40"
        ]
      ]
    },
    "cap": [
      "租户",
      "成员管理",
      "组织",
      "参数配置",
      "通知",
      "审计日志",
      "角色权限"
    ],
    "kind": "table",
    "insight": "",
    "cards": []
  },
  "task-center": {
    "badge": "DPM",
    "title": "任务中心",
    "sub": "任务定义、运行实例、回调、依赖、告警与 SLA",
    "service": "platform-task-center",
    "kpis": [
      {
        "label": "任务定义",
        "val": "48",
        "delta": "+4",
        "note": "已启用",
        "color": "#2563EB",
        "bg": "#EFF6FF",
        "ic": "check",
        "spark": [
          3,
          5,
          4,
          7,
          6,
          9,
          8,
          11
        ]
      },
      {
        "label": "运行中",
        "val": "6",
        "delta": "+2",
        "note": "当前",
        "color": "#0D9488",
        "bg": "#F0FDFA",
        "ic": "play",
        "spark": [
          4,
          4,
          6,
          7,
          8,
          9,
          9,
          10
        ]
      },
      {
        "label": "今日成功",
        "val": "312",
        "delta": "+24",
        "note": "运行记录",
        "color": "#16A34A",
        "bg": "#F0FDF4",
        "ic": "target",
        "spark": [
          7,
          6,
          8,
          7,
          9,
          8,
          10,
          9
        ]
      },
      {
        "label": "今日失败",
        "val": "3",
        "delta": "+1",
        "note": "待处理",
        "color": "#D97706",
        "bg": "#FFFBEB",
        "ic": "warn",
        "spark": [
          5,
          6,
          5,
          7,
          8,
          7,
          9,
          8
        ]
      }
    ],
    "tabs": [
      "任务定义",
      "运行实例",
      "依赖关系",
      "告警"
    ],
    "table": {
      "head": [
        "任务",
        "编码",
        "最近运行",
        "耗时",
        "状态",
        "更新时间"
      ],
      "rows": [
        [
          {
            "text": "元数据同步",
            "color": "green"
          },
          "TASK-META-SYNC",
          "2026-11-02 09:00",
          "32s",
          {
            "text": "成功",
            "color": "green"
          },
          "2026-11-02 09:00"
        ],
        [
          {
            "text": "质量规则扫描",
            "color": "green"
          },
          "TASK-QUALITY",
          "2026-11-02 08:00",
          "1m 18s",
          {
            "text": "成功",
            "color": "green"
          },
          "2026-11-02 08:00"
        ],
        [
          {
            "text": "指标汇总",
            "color": "green"
          },
          "TASK-METRIC",
          "2026-11-02 07:30",
          "2m 04s",
          {
            "text": "运行中",
            "color": "blue"
          },
          "2026-11-02 07:30"
        ],
        [
          {
            "text": "报表订阅推送",
            "color": "green"
          },
          "TASK-REPORT",
          "2026-11-02 07:00",
          "8s",
          {
            "text": "失败",
            "color": "red"
          },
          "2026-11-02 07:00"
        ]
      ]
    },
    "cap": [
      "任务定义",
      "运行实例",
      "回调",
      "任务日志",
      "依赖关系",
      "失败告警",
      "任务 SLA"
    ],
    "kind": "table",
    "insight": "",
    "cards": []
  },
  "scheduler": {
    "badge": "DPM",
    "title": "调度中心",
    "sub": "调度计划、DAG、依赖、日历、补数、重跑与资源组",
    "service": "platform-scheduler",
    "kpis": [
      {
        "label": "调度任务",
        "val": "86",
        "delta": "+8",
        "note": "启用",
        "color": "#2563EB",
        "bg": "#EFF6FF",
        "ic": "clock",
        "spark": [
          3,
          5,
          4,
          7,
          6,
          9,
          8,
          11
        ]
      },
      {
        "label": "今日触发",
        "val": "124",
        "delta": "+16",
        "note": "运行次数",
        "color": "#0D9488",
        "bg": "#F0FDFA",
        "ic": "play",
        "spark": [
          4,
          4,
          6,
          7,
          8,
          9,
          9,
          10
        ]
      },
      {
        "label": "Cron 任务",
        "val": "12",
        "delta": "+2",
        "note": "周期任务",
        "color": "#16A34A",
        "bg": "#F0FDF4",
        "ic": "target",
        "spark": [
          7,
          6,
          8,
          7,
          9,
          8,
          10,
          9
        ]
      },
      {
        "label": "补数",
        "val": "4",
        "delta": "+1",
        "note": "进行中",
        "color": "#D97706",
        "bg": "#FFFBEB",
        "ic": "refresh",
        "spark": [
          5,
          6,
          5,
          7,
          8,
          7,
          9,
          8
        ]
      }
    ],
    "tabs": [
      "调度计划",
      "DAG",
      "日历",
      "补数",
      "资源组"
    ],
    "table": {
      "head": [
        "调度任务",
        "Cron",
        "DAG",
        "下次运行",
        "状态",
        "更新时间"
      ],
      "rows": [
        [
          {
            "text": "每日元数据同步",
            "color": "green"
          },
          "0 0 2 * * *",
          "DAG-META",
          {
            "text": "02:00",
            "color": "green"
          },
          {
            "text": "启用",
            "color": "green"
          },
          "2026-11-02 09:00"
        ],
        [
          {
            "text": "质量规则扫描",
            "color": "green"
          },
          "0 0 * * * *",
          "DAG-QUALITY",
          {
            "text": "10:00",
            "color": "green"
          },
          {
            "text": "启用",
            "color": "green"
          },
          "2026-11-02 09:00"
        ],
        [
          {
            "text": "指标汇总",
            "color": "green"
          },
          "0 30 7 * * *",
          "DAG-METRIC",
          {
            "text": "07:30",
            "color": "green"
          },
          {
            "text": "启用",
            "color": "green"
          },
          "2026-11-02 07:30"
        ],
        [
          {
            "text": "报表订阅",
            "color": "green"
          },
          "0 0 7 * * *",
          "DAG-REPORT",
          {
            "text": "07:00",
            "color": "green"
          },
          {
            "text": "停用",
            "color": "gray"
          },
          "2026-11-01 07:00"
        ]
      ]
    },
    "cap": [
      "调度计划",
      "DAG",
      "任务依赖",
      "定时日历",
      "补数",
      "重跑",
      "资源组",
      "SLA 配置"
    ],
    "kind": "table",
    "insight": "",
    "cards": []
  },
  "ops": {
    "badge": "DPM",
    "title": "运维中心",
    "sub": "告警、工单、SLA、值班、运营分析与成本",
    "service": "platform-operations",
    "kpis": [
      {
        "label": "活跃告警",
        "val": "2",
        "delta": "+1",
        "note": "当前",
        "color": "#2563EB",
        "bg": "#EFF6FF",
        "ic": "warn",
        "spark": [
          3,
          5,
          4,
          7,
          6,
          9,
          8,
          11
        ]
      },
      {
        "label": "待处理工单",
        "val": "14",
        "delta": "+3",
        "note": "本周",
        "color": "#0D9488",
        "bg": "#F0FDFA",
        "ic": "ticket",
        "spark": [
          4,
          4,
          6,
          7,
          8,
          9,
          9,
          10
        ]
      },
      {
        "label": "SLA 达标",
        "val": "96.2%",
        "delta": "+1.2pp",
        "note": "本月",
        "color": "#16A34A",
        "bg": "#F0FDF4",
        "ic": "check",
        "spark": [
          7,
          6,
          8,
          7,
          9,
          8,
          10,
          9
        ]
      },
      {
        "label": "本月成本",
        "val": "€ 128 万",
        "delta": "+6%",
        "note": "分摊",
        "color": "#D97706",
        "bg": "#FFFBEB",
        "ic": "target",
        "spark": [
          5,
          6,
          5,
          7,
          8,
          7,
          9,
          8
        ]
      }
    ],
    "tabs": [
      "告警",
      "工单",
      "值班",
      "成本"
    ],
    "table": {
      "head": [
        "对象",
        "类型",
        "负责人",
        "状态",
        "更新时间"
      ],
      "rows": [
        [
          {
            "text": "元数据同步延迟",
            "color": "green"
          },
          "告警",
          "系统",
          {
            "text": "处理中",
            "color": "blue"
          },
          "2026-11-02 09:12"
        ],
        [
          {
            "text": "质量规则执行失败",
            "color": "green"
          },
          "工单",
          "林晓",
          {
            "text": "待处理",
            "color": "amber"
          },
          "2026-11-02 08:40"
        ],
        [
          {
            "text": "存储成本超预算",
            "color": "green"
          },
          "成本",
          "陈志远",
          {
            "text": "关注",
            "color": "green"
          },
          "2026-11-01 16:20"
        ],
        [
          {
            "text": "夜间值班",
            "color": "green"
          },
          "值班",
          "陈志远",
          {
            "text": "已排班",
            "color": "green"
          },
          "2026-11-01 10:00"
        ]
      ]
    },
    "cap": [
      "告警",
      "工单",
      "工单 SLA",
      "值班",
      "运营分析",
      "成本分摊"
    ],
    "kind": "table",
    "insight": "",
    "cards": []
  },
  "observability": {
    "badge": "DPM",
    "title": "可观测",
    "sub": "服务监控、任务监控、日志、链路、指标与告警",
    "service": "platform-observability",
    "kpis": [
      {
        "label": "服务",
        "val": "27",
        "delta": "全部在线",
        "note": "监控对象",
        "color": "#2563EB",
        "bg": "#EFF6FF",
        "ic": "target",
        "spark": [
          3,
          5,
          4,
          7,
          6,
          9,
          8,
          11
        ]
      },
      {
        "label": "今日链路",
        "val": "12.4k",
        "delta": "+8.2%",
        "note": "trace",
        "color": "#0D9488",
        "bg": "#F0FDFA",
        "ic": "lineage",
        "spark": [
          4,
          4,
          6,
          7,
          8,
          9,
          9,
          10
        ]
      },
      {
        "label": "错误率",
        "val": "0.04%",
        "delta": "-0.02pp",
        "note": "本周",
        "color": "#16A34A",
        "bg": "#F0FDF4",
        "ic": "check",
        "spark": [
          7,
          6,
          8,
          7,
          9,
          8,
          10,
          9
        ]
      },
      {
        "label": "告警",
        "val": "1",
        "delta": "+1",
        "note": "当前",
        "color": "#D97706",
        "bg": "#FFFBEB",
        "ic": "bell",
        "spark": [
          5,
          6,
          5,
          7,
          8,
          7,
          9,
          8
        ]
      }
    ],
    "tabs": [
      "服务监控",
      "任务监控",
      "日志",
      "链路",
      "指标",
      "告警"
    ],
    "table": {
      "head": [
        "服务",
        "状态",
        "平均耗时",
        "错误率",
        "最近心跳",
        "更新时间"
      ],
      "rows": [
        [
          {
            "text": "platform-gateway",
            "color": "green"
          },
          {
            "text": "UP",
            "color": "green"
          },
          "32 ms",
          "0.02%",
          "刚刚",
          "2026-11-02 09:02"
        ],
        [
          {
            "text": "asset-catalog",
            "color": "green"
          },
          {
            "text": "UP",
            "color": "green"
          },
          "46 ms",
          "0.01%",
          "刚刚",
          "2026-11-02 09:02"
        ],
        [
          {
            "text": "analytics-report",
            "color": "green"
          },
          {
            "text": "UP",
            "color": "amber"
          },
          "128 ms",
          "0.08%",
          "1 分钟前",
          "2026-11-02 09:01"
        ],
        [
          {
            "text": "ai-model-gateway",
            "color": "green"
          },
          {
            "text": "UP",
            "color": "green"
          },
          "86 ms",
          "0.00%",
          "刚刚",
          "2026-11-02 09:02"
        ]
      ]
    },
    "cap": [
      "服务监控",
      "任务监控",
      "日志",
      "链路",
      "指标聚合",
      "告警规则",
      "告警记录"
    ],
    "kind": "table",
    "insight": "",
    "cards": []
  },
  "tickets": {
    "badge": "DPM",
    "title": "工单中心",
    "sub": "运维工单、SLA、处理过程与关闭",
    "service": "platform-operations",
    "kpis": [
      {
        "label": "待处理",
        "val": "6",
        "delta": "+2",
        "note": "当前",
        "color": "#2563EB",
        "bg": "#EFF6FF",
        "ic": "ticket",
        "spark": [
          3,
          5,
          4,
          7,
          6,
          9,
          8,
          11
        ]
      },
      {
        "label": "今日关闭",
        "val": "18",
        "delta": "+4",
        "note": "工单",
        "color": "#0D9488",
        "bg": "#F0FDFA",
        "ic": "check",
        "spark": [
          4,
          4,
          6,
          7,
          8,
          9,
          9,
          10
        ]
      },
      {
        "label": "SLA 达标",
        "val": "96.2%",
        "delta": "+1.2pp",
        "note": "本月",
        "color": "#16A34A",
        "bg": "#F0FDF4",
        "ic": "target",
        "spark": [
          7,
          6,
          8,
          7,
          9,
          8,
          10,
          9
        ]
      },
      {
        "label": "超时",
        "val": "1",
        "delta": "-1",
        "note": "较昨日",
        "color": "#D97706",
        "bg": "#FFFBEB",
        "ic": "warn",
        "spark": [
          5,
          6,
          5,
          7,
          8,
          7,
          9,
          8
        ]
      }
    ],
    "tabs": [
      "全部",
      "待处理",
      "处理中",
      "已关闭"
    ],
    "table": {
      "head": [
        "工单",
        "优先级",
        "负责人",
        "SLA",
        "状态",
        "更新时间"
      ],
      "rows": [
        [
          {
            "text": "数据源连接异常",
            "color": "green"
          },
          {
            "text": "高",
            "color": "red"
          },
          "陈志远",
          {
            "text": "剩余 2h",
            "color": "green"
          },
          {
            "text": "处理中",
            "color": "blue"
          },
          "2026-11-02 09:10"
        ],
        [
          {
            "text": "质量任务超时",
            "color": "green"
          },
          {
            "text": "中",
            "color": "amber"
          },
          "林晓",
          {
            "text": "正常",
            "color": "green"
          },
          {
            "text": "待处理",
            "color": "amber"
          },
          "2026-11-02 08:20"
        ],
        [
          {
            "text": "报表订阅未送达",
            "color": "green"
          },
          {
            "text": "高",
            "color": "red"
          },
          "陈志远",
          {
            "text": "剩余 1h",
            "color": "green"
          },
          {
            "text": "处理中",
            "color": "blue"
          },
          "2026-11-02 07:50"
        ],
        [
          {
            "text": "权限申请",
            "color": "green"
          },
          {
            "text": "低",
            "color": "gray"
          },
          "王管家",
          {
            "text": "正常",
            "color": "green"
          },
          {
            "text": "已关闭",
            "color": "green"
          },
          "2026-11-01 16:30"
        ]
      ]
    },
    "cap": [
      "工单列表",
      "工单详情",
      "SLA",
      "评论",
      "关闭"
    ],
    "kind": "table",
    "insight": "",
    "cards": []
  },
  "integration": {
    "badge": "DAP",
    "title": "数据集成",
    "sub": "数据源、连接器、批量同步、CDC、文件/API/消息接入",
    "service": "access-integration",
    "kpis": [
      {
        "label": "数据源",
        "val": "18",
        "delta": "+2",
        "note": "已连接",
        "color": "#2563EB",
        "bg": "#EFF6FF",
        "ic": "db",
        "spark": [
          3,
          5,
          4,
          7,
          6,
          9,
          8,
          11
        ]
      },
      {
        "label": "同步任务",
        "val": "32",
        "delta": "+4",
        "note": "启用",
        "color": "#0D9488",
        "bg": "#F0FDFA",
        "ic": "refresh",
        "spark": [
          4,
          4,
          6,
          7,
          8,
          9,
          9,
          10
        ]
      },
      {
        "label": "今日运行",
        "val": "64",
        "delta": "+12",
        "note": "任务",
        "color": "#16A34A",
        "bg": "#F0FDF4",
        "ic": "play",
        "spark": [
          7,
          6,
          8,
          7,
          9,
          8,
          10,
          9
        ]
      },
      {
        "label": "平均延迟",
        "val": "4.2 s",
        "delta": "-0.8s",
        "note": "CDC",
        "color": "#D97706",
        "bg": "#FFFBEB",
        "ic": "clock",
        "spark": [
          5,
          6,
          5,
          7,
          8,
          7,
          9,
          8
        ]
      }
    ],
    "tabs": [
      "数据源",
      "同步任务",
      "运行记录",
      "位点",
      "校验"
    ],
    "table": {
      "head": [
        "任务",
        "源端",
        "目标端",
        "模式",
        "状态",
        "更新时间"
      ],
      "rows": [
        [
          {
            "text": "HIS 患者数据",
            "color": "green"
          },
          "PostgreSQL",
          "dam_asset",
          "INCREMENTAL",
          {
            "text": "运行中",
            "color": "blue"
          },
          "2026-11-02 09:00"
        ],
        [
          {
            "text": "LIS 检验结果",
            "color": "green"
          },
          "PostgreSQL",
          "dam_asset",
          "FULL",
          {
            "text": "成功",
            "color": "green"
          },
          "2026-11-02 08:30"
        ],
        [
          {
            "text": "文件接入 · 运营月报",
            "color": "green"
          },
          "FILE / Excel",
          "dam_asset",
          "FULL",
          {
            "text": "成功",
            "color": "green"
          },
          "2026-11-02 08:10"
        ],
        [
          {
            "text": "API 接入 · 患者查询",
            "color": "green"
          },
          "HTTP API",
          "dam_asset",
          "FULL",
          {
            "text": "等待",
            "color": "gray"
          },
          "2026-11-02 08:00"
        ]
      ]
    },
    "cap": [
      "数据源与连接器",
      "批量同步",
      "CDC 实时同步",
      "文件接入",
      "API 接入",
      "消息接入",
      "字段映射",
      "同步任务",
      "增量位点",
      "数据校验",
      "同步监控"
    ],
    "kind": "table",
    "insight": "",
    "cards": []
  },
  "develop": {
    "badge": "DPP",
    "title": "数据开发",
    "sub": "SQL/脚本开发、调试、任务编排、版本、发布与 UDF",
    "service": "processing-develop",
    "kpis": [
      {
        "label": "开发脚本",
        "val": "86",
        "delta": "+8",
        "note": "当前",
        "color": "#2563EB",
        "bg": "#EFF6FF",
        "ic": "play",
        "spark": [
          3,
          5,
          4,
          7,
          6,
          9,
          8,
          11
        ]
      },
      {
        "label": "开发任务",
        "val": "48",
        "delta": "+4",
        "note": "可调度",
        "color": "#0D9488",
        "bg": "#F0FDFA",
        "ic": "check",
        "spark": [
          4,
          4,
          6,
          7,
          8,
          9,
          9,
          10
        ]
      },
      {
        "label": "执行中",
        "val": "5",
        "delta": "+2",
        "note": "任务",
        "color": "#16A34A",
        "bg": "#F0FDF4",
        "ic": "clock",
        "spark": [
          7,
          6,
          8,
          7,
          9,
          8,
          10,
          9
        ]
      },
      {
        "label": "已发布",
        "val": "32",
        "delta": "+6",
        "note": "版本",
        "color": "#D97706",
        "bg": "#FFFBEB",
        "ic": "upload",
        "spark": [
          5,
          6,
          5,
          7,
          8,
          7,
          9,
          8
        ]
      }
    ],
    "tabs": [
      "SQL 开发",
      "任务编排",
      "UDF",
      "资源组"
    ],
    "table": {
      "head": [
        "脚本/任务",
        "类型",
        "最近执行",
        "耗时",
        "状态",
        "更新时间"
      ],
      "rows": [
        [
          {
            "text": "dwd_visit_fee_detail",
            "color": "green"
          },
          "SQL 脚本",
          "2026-11-02 09:00",
          "32s",
          {
            "text": "成功",
            "color": "green"
          },
          "2026-11-02 09:00"
        ],
        [
          {
            "text": "门诊工作量汇总",
            "color": "green"
          },
          "SQL 脚本",
          "2026-11-02 08:30",
          "1m 12s",
          {
            "text": "成功",
            "color": "green"
          },
          "2026-11-02 08:30"
        ],
        [
          {
            "text": "费用明细清洗",
            "color": "green"
          },
          "任务",
          "2026-11-02 08:00",
          "2m 04s",
          {
            "text": "执行中",
            "color": "blue"
          },
          "2026-11-02 08:00"
        ],
        [
          {
            "text": "门诊金额校验 UDF",
            "color": "green"
          },
          "UDF",
          "2026-11-01 16:20",
          "<1s",
          {
            "text": "已发布",
            "color": "green"
          },
          "2026-11-01 16:20"
        ]
      ]
    },
    "cap": [
      "SQL 开发",
      "脚本开发",
      "任务编排",
      "开发调试",
      "版本管理",
      "发布管理",
      "UDF 管理",
      "资源组"
    ],
    "kind": "table",
    "insight": "",
    "cards": []
  },
  "models": {
    "badge": "DPP",
    "title": "模型管理",
    "sub": "主题域、数仓分层、逻辑/物理模型、审批与 DDL",
    "service": "processing-model",
    "kpis": [
      {
        "label": "数据模型",
        "val": "24",
        "delta": "+2",
        "note": "已发布",
        "color": "#2563EB",
        "bg": "#EFF6FF",
        "ic": "model",
        "spark": [
          3,
          5,
          4,
          7,
          6,
          9,
          8,
          11
        ]
      },
      {
        "label": "主题域",
        "val": "5",
        "delta": "+1",
        "note": "业务域",
        "color": "#0D9488",
        "bg": "#F0FDFA",
        "ic": "layers",
        "spark": [
          4,
          4,
          6,
          7,
          8,
          9,
          9,
          10
        ]
      },
      {
        "label": "模型字段",
        "val": "1,824",
        "delta": "+86",
        "note": "字段",
        "color": "#16A34A",
        "bg": "#F0FDF4",
        "ic": "db",
        "spark": [
          7,
          6,
          8,
          7,
          9,
          8,
          10,
          9
        ]
      },
      {
        "label": "待审批",
        "val": "3",
        "delta": "+1",
        "note": "模型",
        "color": "#D97706",
        "bg": "#FFFBEB",
        "ic": "check",
        "spark": [
          5,
          6,
          5,
          7,
          8,
          7,
          9,
          8
        ]
      }
    ],
    "tabs": [
      "主题域",
      "逻辑模型",
      "物理模型",
      "模型审批",
      "DDL"
    ],
    "table": {
      "head": [
        "模型",
        "主题域",
        "分层",
        "字段数",
        "状态",
        "更新时间"
      ],
      "rows": [
        [
          {
            "text": "dwd_visit_fee_detail",
            "color": "green"
          },
          "财务结算",
          "DWD",
          "24",
          {
            "text": "已发布",
            "color": "green"
          },
          "2026-11-01 16:20"
        ],
        [
          {
            "text": "dws_outpatient_visit_agg",
            "color": "green"
          },
          "运营管理",
          "DWS",
          "28",
          {
            "text": "已发布",
            "color": "green"
          },
          "2026-11-01 15:40"
        ],
        [
          {
            "text": "ads_outpatient_workload",
            "color": "green"
          },
          "运营管理",
          "ADS",
          "12",
          {
            "text": "待审批",
            "color": "amber"
          },
          "2026-11-01 11:10"
        ],
        [
          {
            "text": "dim_patient",
            "color": "green"
          },
          "患者服务",
          "DIM",
          "18",
          {
            "text": "草稿",
            "color": "gray"
          },
          "2026-10-31 17:02"
        ]
      ]
    },
    "cap": [
      "主题域",
      "数仓分层",
      "逻辑模型",
      "物理模型",
      "模型变更",
      "模型审批",
      "DDL 管理"
    ],
    "kind": "table",
    "insight": "",
    "cards": []
  },
  "service": {
    "badge": "DSP",
    "title": "数据服务",
    "sub": "数据 API、版本、API Key、配额、限流、SDK 与调用审计",
    "service": "service-api",
    "kpis": [
      {
        "label": "数据 API",
        "val": "42",
        "delta": "+6",
        "note": "当前",
        "color": "#2563EB",
        "bg": "#EFF6FF",
        "ic": "link",
        "spark": [
          3,
          5,
          4,
          7,
          6,
          9,
          8,
          11
        ]
      },
      {
        "label": "已发布",
        "val": "36",
        "delta": "+4",
        "note": "API",
        "color": "#0D9488",
        "bg": "#F0FDFA",
        "ic": "upload",
        "spark": [
          4,
          4,
          6,
          7,
          8,
          9,
          9,
          10
        ]
      },
      {
        "label": "今日调用",
        "val": "18.4k",
        "delta": "+12%",
        "note": "请求",
        "color": "#16A34A",
        "bg": "#F0FDF4",
        "ic": "target",
        "spark": [
          7,
          6,
          8,
          7,
          9,
          8,
          10,
          9
        ]
      },
      {
        "label": "限流触发",
        "val": "0",
        "delta": "-2",
        "note": "次数",
        "color": "#D97706",
        "bg": "#FFFBEB",
        "ic": "warn",
        "spark": [
          5,
          6,
          5,
          7,
          8,
          7,
          9,
          8
        ]
      }
    ],
    "tabs": [
      "API 目录",
      "版本管理",
      "API Key",
      "配额",
      "调用审计"
    ],
    "table": {
      "head": [
        "API",
        "编码",
        "版本",
        "今日调用",
        "状态",
        "更新时间"
      ],
      "rows": [
        [
          {
            "text": "患者主索引查询",
            "color": "green"
          },
          "patient.master.query",
          "v2.1",
          "8,420",
          {
            "text": "已发布",
            "color": "green"
          },
          "2026-11-02 09:10"
        ],
        [
          {
            "text": "就诊记录查询",
            "color": "green"
          },
          "visit.record.query",
          "v1.8",
          "4,286",
          {
            "text": "已发布",
            "color": "green"
          },
          "2026-11-01 16:30"
        ],
        [
          {
            "text": "费用明细查询",
            "color": "green"
          },
          "fee.detail.query",
          "v1.2",
          "2,940",
          {
            "text": "待发布",
            "color": "amber"
          },
          "2026-10-31 11:20"
        ],
        [
          {
            "text": "检验结果查询",
            "color": "green"
          },
          "lis.result.query",
          "v1.0",
          "1,204",
          {
            "text": "草稿",
            "color": "gray"
          },
          "2026-10-30 14:42"
        ]
      ]
    },
    "cap": [
      "数据 API 目录",
      "API 版本",
      "发布/下线",
      "API Key",
      "配额",
      "限流",
      "JS/Java SDK",
      "调用审计"
    ],
    "kind": "table",
    "insight": "",
    "cards": []
  },
  "metrics": {
    "badge": "DAN",
    "title": "指标中心",
    "sub": "指标分类、定义、公式、取数规则、维度、时间粒度、版本与血缘",
    "service": "analytics-metric",
    "kpis": [
      {
        "label": "指标总数",
        "val": "286",
        "delta": "+18",
        "note": "本月",
        "color": "#2563EB",
        "bg": "#EFF6FF",
        "ic": "target",
        "spark": [
          3,
          5,
          4,
          7,
          6,
          9,
          8,
          11
        ]
      },
      {
        "label": "已发布",
        "val": "212",
        "delta": "74.1%",
        "note": "占比",
        "color": "#0D9488",
        "bg": "#F0FDFA",
        "ic": "upload",
        "spark": [
          4,
          4,
          6,
          7,
          8,
          9,
          9,
          10
        ]
      },
      {
        "label": "待审批",
        "val": "18",
        "delta": "+4",
        "note": "指标",
        "color": "#16A34A",
        "bg": "#F0FDF4",
        "ic": "check",
        "spark": [
          7,
          6,
          8,
          7,
          9,
          8,
          10,
          9
        ]
      },
      {
        "label": "血缘覆盖",
        "val": "91.0%",
        "delta": "+2.2pp",
        "note": "指标",
        "color": "#D97706",
        "bg": "#FFFBEB",
        "ic": "lineage",
        "spark": [
          5,
          6,
          5,
          7,
          8,
          7,
          9,
          8
        ]
      }
    ],
    "tabs": [
      "指标目录",
      "版本",
      "审批",
      "公式",
      "血缘"
    ],
    "table": {
      "head": [
        "指标",
        "编码",
        "主题域",
        "负责人",
        "状态",
        "更新时间"
      ],
      "rows": [
        [
          {
            "text": "门诊量",
            "color": "green"
          },
          "MET-OP-VISIT",
          "运营管理",
          "陈志远",
          {
            "text": "已发布",
            "color": "green"
          },
          "2026-11-02 09:00"
        ],
        [
          {
            "text": "门诊收入",
            "color": "green"
          },
          "MET-OP-FEE",
          "财务结算",
          "李分析",
          {
            "text": "已发布",
            "color": "green"
          },
          "2026-11-01 16:20"
        ],
        [
          {
            "text": "患者满意度",
            "color": "green"
          },
          "MET-PT-SATISFY",
          "患者服务",
          "林晓",
          {
            "text": "待审批",
            "color": "amber"
          },
          "2026-10-31 11:10"
        ],
        [
          {
            "text": "药占比",
            "color": "green"
          },
          "MET-DRUG-RATIO",
          "临床诊疗",
          "王管家",
          {
            "text": "草稿",
            "color": "gray"
          },
          "2026-10-30 14:30"
        ]
      ]
    },
    "cap": [
      "指标分类",
      "指标定义",
      "计算公式",
      "取数规则",
      "统计维度",
      "时间粒度",
      "指标版本",
      "指标审批",
      "语义模型",
      "指标值",
      "指标血缘"
    ],
    "kind": "table",
    "insight": "",
    "cards": []
  },
  "reports": {
    "badge": "DAN",
    "title": "报表分析",
    "sub": "报表目录、设计、自助分析、下钻、导出、订阅与血缘",
    "service": "analytics-report",
    "kpis": [
      {
        "label": "报表",
        "val": "148",
        "delta": "+12",
        "note": "当前",
        "color": "#2563EB",
        "bg": "#EFF6FF",
        "ic": "doc",
        "spark": [
          3,
          5,
          4,
          7,
          6,
          9,
          8,
          11
        ]
      },
      {
        "label": "已发布",
        "val": "126",
        "delta": "85.1%",
        "note": "占比",
        "color": "#0D9488",
        "bg": "#F0FDFA",
        "ic": "upload",
        "spark": [
          4,
          4,
          6,
          7,
          8,
          9,
          9,
          10
        ]
      },
      {
        "label": "订阅",
        "val": "36",
        "delta": "+6",
        "note": "定时推送",
        "color": "#16A34A",
        "bg": "#F0FDF4",
        "ic": "bell",
        "spark": [
          7,
          6,
          8,
          7,
          9,
          8,
          10,
          9
        ]
      },
      {
        "label": "导出任务",
        "val": "5",
        "delta": "+2",
        "note": "近 24h",
        "color": "#D97706",
        "bg": "#FFFBEB",
        "ic": "download",
        "spark": [
          5,
          6,
          5,
          7,
          8,
          7,
          9,
          8
        ]
      }
    ],
    "tabs": [
      "报表目录",
      "设计器",
      "自助分析",
      "订阅",
      "导出"
    ],
    "table": {
      "head": [
        "报表",
        "编码",
        "主题域",
        "负责人",
        "状态",
        "更新时间"
      ],
      "rows": [
        [
          {
            "text": "门诊工作量报表",
            "color": "green"
          },
          "RPT-OP-001",
          "运营管理",
          "陈志远",
          {
            "text": "已发布",
            "color": "green"
          },
          "2026-11-02 09:21"
        ],
        [
          {
            "text": "收入日报",
            "color": "green"
          },
          "RPT-FIN-002",
          "财务结算",
          "李分析",
          {
            "text": "已发布",
            "color": "green"
          },
          "2026-11-01 17:40"
        ],
        [
          {
            "text": "科室成本核算",
            "color": "green"
          },
          "RPT-FIN-003",
          "运营管理",
          "陈志远",
          {
            "text": "待发布",
            "color": "amber"
          },
          "2026-10-28 09:33"
        ],
        [
          {
            "text": "患者主索引分析",
            "color": "green"
          },
          "RPT-PT-001",
          "患者服务",
          "王管家",
          {
            "text": "已发布",
            "color": "green"
          },
          "2026-10-27 15:48"
        ]
      ]
    },
    "cap": [
      "报表目录",
      "报表设计",
      "自助分析",
      "看板",
      "下钻",
      "导出",
      "订阅",
      "报表血缘"
    ],
    "kind": "table",
    "insight": "",
    "cards": []
  },
  "dashboards": {
    "badge": "DAN",
    "title": "看板",
    "sub": "运营管理看板、卡片、布局与渲染",
    "service": "analytics-report",
    "kpis": [
      {
        "label": "看板",
        "val": "12",
        "delta": "+3",
        "note": "当前",
        "color": "#2563EB",
        "bg": "#EFF6FF",
        "ic": "layout",
        "spark": [
          3,
          5,
          4,
          7,
          6,
          9,
          8,
          11
        ]
      },
      {
        "label": "卡片",
        "val": "86",
        "delta": "+8",
        "note": "组件",
        "color": "#0D9488",
        "bg": "#F0FDFA",
        "ic": "grid",
        "spark": [
          4,
          4,
          6,
          7,
          8,
          9,
          9,
          10
        ]
      },
      {
        "label": "今日访问",
        "val": "1,204",
        "delta": "+18%",
        "note": "访问次数",
        "color": "#16A34A",
        "bg": "#F0FDF4",
        "ic": "eye",
        "spark": [
          7,
          6,
          8,
          7,
          9,
          8,
          10,
          9
        ]
      },
      {
        "label": "刷新异常",
        "val": "2",
        "delta": "+1",
        "note": "待处理",
        "color": "#D97706",
        "bg": "#FFFBEB",
        "ic": "warn",
        "spark": [
          5,
          6,
          5,
          7,
          8,
          7,
          9,
          8
        ]
      }
    ],
    "tabs": [
      "运营看板",
      "财务看板",
      "质量看板"
    ],
    "table": {
      "head": [
        "看板",
        "卡片数",
        "负责部门",
        "最近刷新",
        "状态",
        "更新时间"
      ],
      "rows": [
        [
          {
            "text": "运营管理看板",
            "color": "green"
          },
          "12",
          "信息中心",
          "2 分钟前",
          {
            "text": "正常",
            "color": "green"
          },
          "2026-11-02 09:02"
        ],
        [
          {
            "text": "财务运营看板",
            "color": "green"
          },
          "8",
          "财务部",
          "5 分钟前",
          {
            "text": "正常",
            "color": "green"
          },
          "2026-11-02 08:58"
        ],
        [
          {
            "text": "数据质量看板",
            "color": "green"
          },
          "6",
          "数据治理部",
          "10 分钟前",
          {
            "text": "刷新异常",
            "color": "amber"
          },
          "2026-11-02 08:52"
        ],
        [
          {
            "text": "门诊实时看板",
            "color": "green"
          },
          "10",
          "门诊部",
          "刚刚",
          {
            "text": "正常",
            "color": "green"
          },
          "2026-11-02 09:06"
        ]
      ]
    },
    "cap": [
      "看板列表",
      "布局 JSON",
      "卡片数据",
      "渲染",
      "前端查看"
    ],
    "kind": "table",
    "insight": "",
    "cards": []
  },
  "app-studio": {
    "badge": "DAPP",
    "title": "应用工坊",
    "sub": "低代码页面、组件、数据绑定、发布与版本",
    "service": "app-studio",
    "kpis": [
      {
        "label": "应用",
        "val": "8",
        "delta": "+2",
        "note": "当前",
        "color": "#2563EB",
        "bg": "#EFF6FF",
        "ic": "play",
        "spark": [
          3,
          5,
          4,
          7,
          6,
          9,
          8,
          11
        ]
      },
      {
        "label": "页面",
        "val": "36",
        "delta": "+6",
        "note": "页面数",
        "color": "#0D9488",
        "bg": "#F0FDFA",
        "ic": "layout",
        "spark": [
          4,
          4,
          6,
          7,
          8,
          9,
          9,
          10
        ]
      },
      {
        "label": "组件",
        "val": "24",
        "delta": "+4",
        "note": "组件库",
        "color": "#16A34A",
        "bg": "#F0FDF4",
        "ic": "grid",
        "spark": [
          7,
          6,
          8,
          7,
          9,
          8,
          10,
          9
        ]
      },
      {
        "label": "已发布",
        "val": "6",
        "delta": "+2",
        "note": "应用",
        "color": "#D97706",
        "bg": "#FFFBEB",
        "ic": "upload",
        "spark": [
          5,
          6,
          5,
          7,
          8,
          7,
          9,
          8
        ]
      }
    ],
    "tabs": [
      "应用",
      "页面",
      "组件",
      "发布"
    ],
    "table": {
      "head": [
        "应用",
        "编码",
        "页面数",
        "负责人",
        "状态",
        "更新时间"
      ],
      "rows": [
        [
          {
            "text": "门诊运营应用",
            "color": "green"
          },
          "APP-OP-001",
          "8",
          "陈志远",
          {
            "text": "已发布",
            "color": "green"
          },
          "2026-11-01 16:20"
        ],
        [
          {
            "text": "患者服务应用",
            "color": "green"
          },
          "APP-PT-001",
          "6",
          "王管家",
          {
            "text": "已发布",
            "color": "green"
          },
          "2026-10-30 11:10"
        ],
        [
          {
            "text": "质量整改应用",
            "color": "green"
          },
          "APP-QA-001",
          "4",
          "林晓",
          {
            "text": "草稿",
            "color": "gray"
          },
          "2026-10-29 14:30"
        ],
        [
          {
            "text": "管理驾驶舱",
            "color": "green"
          },
          "APP-BI-001",
          "12",
          "陈志远",
          {
            "text": "待发布",
            "color": "amber"
          },
          "2026-10-28 09:10"
        ]
      ]
    },
    "cap": [
      "应用列表",
      "页面设计",
      "组件库",
      "数据绑定",
      "发布",
      "版本"
    ],
    "kind": "table",
    "insight": "",
    "cards": []
  },
  "app-market": {
    "badge": "DAPP",
    "title": "数据市场",
    "sub": "数据产品、目录、上架、订阅、审批、计量、计费与评价",
    "service": "app-market",
    "kpis": [
      {
        "label": "数据产品",
        "val": "18",
        "delta": "+4",
        "note": "当前",
        "color": "#2563EB",
        "bg": "#EFF6FF",
        "ic": "spark",
        "spark": [
          3,
          5,
          4,
          7,
          6,
          9,
          8,
          11
        ]
      },
      {
        "label": "已上架",
        "val": "14",
        "delta": "77.8%",
        "note": "占比",
        "color": "#0D9488",
        "bg": "#F0FDFA",
        "ic": "upload",
        "spark": [
          4,
          4,
          6,
          7,
          8,
          9,
          9,
          10
        ]
      },
      {
        "label": "订阅",
        "val": "42",
        "delta": "+8",
        "note": "总订阅",
        "color": "#16A34A",
        "bg": "#F0FDF4",
        "ic": "check",
        "spark": [
          7,
          6,
          8,
          7,
          9,
          8,
          10,
          9
        ]
      },
      {
        "label": "本月收入",
        "val": "¥86 万",
        "delta": "+12%",
        "note": "计费",
        "color": "#D97706",
        "bg": "#FFFBEB",
        "ic": "target",
        "spark": [
          5,
          6,
          5,
          7,
          8,
          7,
          9,
          8
        ]
      }
    ],
    "tabs": [
      "产品目录",
      "订阅",
      "审批",
      "计量计费",
      "评价"
    ],
    "table": {
      "head": [
        "数据产品",
        "供应商",
        "分类",
        "订阅数",
        "状态",
        "更新时间"
      ],
      "rows": [
        [
          {
            "text": "患者主索引 API",
            "color": "green"
          },
          "平台",
          "患者服务",
          "12",
          {
            "text": "已上架",
            "color": "green"
          },
          "2026-11-01 16:20"
        ],
        [
          {
            "text": "门诊运营看板",
            "color": "green"
          },
          "平台",
          "运营管理",
          "8",
          {
            "text": "已上架",
            "color": "green"
          },
          "2026-10-31 11:10"
        ],
        [
          {
            "text": "质量规则包",
            "color": "green"
          },
          "平台",
          "数据治理",
          "6",
          {
            "text": "审核中",
            "color": "amber"
          },
          "2026-10-30 14:30"
        ],
        [
          {
            "text": "临床科研数据集",
            "color": "green"
          },
          "平台",
          "科研教学",
          "4",
          {
            "text": "草稿",
            "color": "gray"
          },
          "2026-10-29 09:10"
        ]
      ]
    },
    "cap": [
      "数据产品",
      "产品上架",
      "产品目录",
      "订阅",
      "审批",
      "计量",
      "计费",
      "评价"
    ],
    "kind": "table",
    "insight": "",
    "cards": []
  },
  "prompts": {
    "badge": "AI",
    "title": "Prompt 模板",
    "sub": "Prompt 模板、变量配方、版本与启用状态",
    "service": "ai-workbench",
    "kpis": [
      {
        "label": "模板",
        "val": "24",
        "delta": "+4",
        "note": "当前",
        "color": "#2563EB",
        "bg": "#EFF6FF",
        "ic": "doc",
        "spark": [
          3,
          5,
          4,
          7,
          6,
          9,
          8,
          11
        ]
      },
      {
        "label": "变量",
        "val": "86",
        "delta": "+12",
        "note": "变量数",
        "color": "#0D9488",
        "bg": "#F0FDFA",
        "ic": "book",
        "spark": [
          4,
          4,
          6,
          7,
          8,
          9,
          9,
          10
        ]
      },
      {
        "label": "已启用",
        "val": "18",
        "delta": "75%",
        "note": "占比",
        "color": "#16A34A",
        "bg": "#F0FDF4",
        "ic": "check",
        "spark": [
          7,
          6,
          8,
          7,
          9,
          8,
          10,
          9
        ]
      },
      {
        "label": "今日调用",
        "val": "1,240",
        "delta": "+18%",
        "note": "调用",
        "color": "#D97706",
        "bg": "#FFFBEB",
        "ic": "spark",
        "spark": [
          5,
          6,
          5,
          7,
          8,
          7,
          9,
          8
        ]
      }
    ],
    "tabs": [
      "模板库",
      "变量",
      "版本"
    ],
    "table": {
      "head": [
        "模板",
        "编码",
        "场景",
        "版本",
        "状态",
        "更新时间"
      ],
      "rows": [
        [
          {
            "text": "报表 SQL 生成",
            "color": "green"
          },
          "PROMPT-REPORT-SQL",
          "报表开发",
          "v2.1",
          {
            "text": "启用",
            "color": "green"
          },
          "2026-11-01 16:20"
        ],
        [
          {
            "text": "字段中文注释",
            "color": "green"
          },
          "PROMPT-COMMENT",
          "元数据治理",
          "v1.4",
          {
            "text": "启用",
            "color": "green"
          },
          "2026-10-30 11:10"
        ],
        [
          {
            "text": "质量规则解释",
            "color": "green"
          },
          "PROMPT-QUALITY",
          "数据质量",
          "v1.0",
          {
            "text": "停用",
            "color": "gray"
          },
          "2026-10-29 14:30"
        ],
        [
          {
            "text": "血缘链路摘要",
            "color": "green"
          },
          "PROMPT-LINEAGE",
          "数据血缘",
          "v1.2",
          {
            "text": "启用",
            "color": "green"
          },
          "2026-10-28 09:10"
        ]
      ]
    },
    "cap": [
      "Prompt 模板",
      "变量渲染",
      "版本",
      "启用",
      "场景"
    ],
    "kind": "table",
    "insight": "",
    "cards": []
  },
  "knowledge": {
    "badge": "AI",
    "title": "知识中心",
    "sub": "知识分类、业务术语、指标解释、标准说明、案例、同义词与 WeKnora 同步",
    "service": "ai-knowledge",
    "kpis": [
      {
        "label": "知识文档",
        "val": "86",
        "delta": "+12",
        "note": "当前",
        "color": "#2563EB",
        "bg": "#EFF6FF",
        "ic": "book",
        "spark": [
          3,
          5,
          4,
          7,
          6,
          9,
          8,
          11
        ]
      },
      {
        "label": "知识分类",
        "val": "12",
        "delta": "+2",
        "note": "分类数",
        "color": "#0D9488",
        "bg": "#F0FDFA",
        "ic": "layers",
        "spark": [
          4,
          4,
          6,
          7,
          8,
          9,
          9,
          10
        ]
      },
      {
        "label": "已发布",
        "val": "74",
        "delta": "86%",
        "note": "占比",
        "color": "#16A34A",
        "bg": "#F0FDF4",
        "ic": "upload",
        "spark": [
          7,
          6,
          8,
          7,
          9,
          8,
          10,
          9
        ]
      },
      {
        "label": "RAG 命中",
        "val": "92.4%",
        "delta": "+2.1pp",
        "note": "检索质量",
        "color": "#D97706",
        "bg": "#FFFBEB",
        "ic": "target",
        "spark": [
          5,
          6,
          5,
          7,
          8,
          7,
          9,
          8
        ]
      }
    ],
    "tabs": [
      "知识库",
      "业务术语",
      "指标解释",
      "同步记录"
    ],
    "table": {
      "head": [
        "知识点",
        "分类",
        "类型",
        "状态",
        "更新时间"
      ],
      "rows": [
        [
          {
            "text": "门诊量",
            "color": "green"
          },
          "业务术语",
          "术语",
          {
            "text": "已发布",
            "color": "green"
          },
          "2026-11-01 16:20"
        ],
        [
          {
            "text": "费用金额",
            "color": "green"
          },
          "指标解释",
          "指标",
          {
            "text": "已发布",
            "color": "green"
          },
          "2026-10-30 11:10"
        ],
        [
          {
            "text": "三级公立医院绩效考核",
            "color": "green"
          },
          "标准说明",
          "标准",
          {
            "text": "已发布",
            "color": "green"
          },
          "2026-10-29 14:30"
        ],
        [
          {
            "text": "住院费用明细口径",
            "color": "green"
          },
          "案例分析",
          "案例",
          {
            "text": "草稿",
            "color": "gray"
          },
          "2026-10-28 09:10"
        ]
      ]
    },
    "cap": [
      "知识分类",
      "业务术语",
      "指标解释",
      "标准说明",
      "案例",
      "变更记录",
      "同义词",
      "WeKnora 同步"
    ],
    "kind": "table",
    "insight": "",
    "cards": []
  },
  "ai-eval": {
    "badge": "AI",
    "title": "AI 评测",
    "sub": "评测集、样本、评分、审核与反馈",
    "service": "ai-workbench",
    "kpis": [
      {
        "label": "评测集",
        "val": "6",
        "delta": "+2",
        "note": "当前",
        "color": "#2563EB",
        "bg": "#EFF6FF",
        "ic": "check",
        "spark": [
          3,
          5,
          4,
          7,
          6,
          9,
          8,
          11
        ]
      },
      {
        "label": "样本",
        "val": "1,200",
        "delta": "+200",
        "note": "样本数",
        "color": "#0D9488",
        "bg": "#F0FDFA",
        "ic": "book",
        "spark": [
          4,
          4,
          6,
          7,
          8,
          9,
          9,
          10
        ]
      },
      {
        "label": "平均分",
        "val": "92.4",
        "delta": "+1.8",
        "note": "得分",
        "color": "#16A34A",
        "bg": "#F0FDF4",
        "ic": "target",
        "spark": [
          7,
          6,
          8,
          7,
          9,
          8,
          10,
          9
        ]
      },
      {
        "label": "低分样本",
        "val": "12",
        "delta": "+3",
        "note": "待复核",
        "color": "#D97706",
        "bg": "#FFFBEB",
        "ic": "warn",
        "spark": [
          5,
          6,
          5,
          7,
          8,
          7,
          9,
          8
        ]
      }
    ],
    "tabs": [
      "评测任务",
      "评测集",
      "低分样本",
      "反馈"
    ],
    "table": {
      "head": [
        "评测",
        "模型",
        "样本数",
        "平均分",
        "状态",
        "更新时间"
      ],
      "rows": [
        [
          {
            "text": "报表 SQL 生成评测",
            "color": "green"
          },
          "my-llm",
          "320",
          {
            "text": "94.2",
            "color": "green"
          },
          {
            "text": "已完成",
            "color": "green"
          },
          "2026-11-01 16:20"
        ],
        [
          {
            "text": "字段注释评测",
            "color": "green"
          },
          "my-llm",
          "240",
          {
            "text": "91.8",
            "color": "green"
          },
          {
            "text": "已完成",
            "color": "green"
          },
          "2026-10-31 11:10"
        ],
        [
          {
            "text": "血缘摘要评测",
            "color": "green"
          },
          "my-llm",
          "180",
          {
            "text": "88.4",
            "color": "amber"
          },
          {
            "text": "进行中",
            "color": "blue"
          },
          "2026-10-30 14:30"
        ],
        [
          {
            "text": "知识问答评测",
            "color": "green"
          },
          "my-llm",
          "460",
          {
            "text": "90.6",
            "color": "green"
          },
          {
            "text": "已完成",
            "color": "green"
          },
          "2026-10-29 09:10"
        ]
      ]
    },
    "cap": [
      "评测任务",
      "评测集",
      "样本",
      "评分",
      "低分通知",
      "反馈",
      "审核"
    ],
    "kind": "table",
    "insight": "",
    "cards": []
  }
};

/* ------------------------------ data ------------------------------ */
const KPI_SETS = {
  '7': [
    {label:'资产总数', val:'1,286', delta:'+12.4%', note:'较上周', color:'#2563EB', bg:'#EFF6FF', spark:[3,5,4,7,6,9,8,11]},
    {label:'已发布资产', val:'1,042', delta:'81.0%', note:'发布率', color:'#0D9488', bg:'#F0FDFA', spark:[4,4,6,7,8,9,9,10]},
    {label:'质量通过率', val:'96.4%', delta:'+1.8pp', note:'较上周', color:'#16A34A', bg:'#F0FDF4', spark:[7,6,8,7,9,8,10,9]},
    {label:'敏感字段', val:'318', delta:'12 待复核', note:'安全管控', color:'#D97706', bg:'#FFFBEB', spark:[5,6,5,7,8,7,9,8]}
  ],
  '30': [
    {label:'资产总数', val:'1,286', delta:'+18.2%', note:'较上月', color:'#2563EB', bg:'#EFF6FF', spark:[2,3,4,5,6,7,9,10]},
    {label:'已发布资产', val:'1,042', delta:'81.0%', note:'发布率', color:'#0D9488', bg:'#F0FDFA', spark:[3,4,5,6,7,8,9,10]},
    {label:'质量通过率', val:'95.1%', delta:'+0.6pp', note:'较上月', color:'#16A34A', bg:'#F0FDF4', spark:[6,7,6,8,8,9,9,9]},
    {label:'敏感字段', val:'318', delta:'21 待复核', note:'安全管控', color:'#D97706', bg:'#FFFBEB', spark:[4,5,6,6,7,8,8,9]}
  ],
  '90': [
    {label:'资产总数', val:'1,286', delta:'+31.5%', note:'较上季', color:'#2563EB', bg:'#EFF6FF', spark:[1,2,3,4,6,8,9,11]},
    {label:'已发布资产', val:'1,042', delta:'81.0%', note:'发布率', color:'#0D9488', bg:'#F0FDFA', spark:[2,3,5,6,7,8,9,10]},
    {label:'质量通过率', val:'93.8%', delta:'+2.4pp', note:'较上季', color:'#16A34A', bg:'#F0FDF4', spark:[5,6,7,7,8,8,9,9]},
    {label:'敏感字段', val:'318', delta:'35 待复核', note:'安全管控', color:'#D97706', bg:'#FFFBEB', spark:[3,4,5,6,7,7,8,9]}
  ]
};
['7','30','90'].forEach(r=>KPI_SETS[r].forEach((k,i)=>{ k.ic = ['folder','check','target','shield'][i]; }));
const DOMAINS = [
  {name:'患者服务', val:386, color:'#2563EB'}, {name:'临床诊疗', val:312, color:'#0D9488'},
  {name:'运营管理', val:248, color:'#7C3AED'}, {name:'财务结算', val:196, color:'#D97706'},
  {name:'科研教学', val:144, color:'#EC4899'}
];
const TODOS = [
  {title:'质量规则待复核', sub:'3 条规则检测异常', n:3, color:'#DC2626', bg:'#FEF2F2'},
  {title:'敏感字段待定级', sub:'新增 12 个字段', n:12, color:'#D97706', bg:'#FFFBEB'},
  {title:'资产待发布', sub:'草稿 8 个', n:8, color:'#2563EB', bg:'#EFF6FF'},
  {title:'元数据同步失败', sub:'2 个数据源', n:2, color:'#7C3AED', bg:'#F5F3FF'}
];
const ACTIVITIES = [
  {who:'陈志远', act:'发布了资产', obj:'门诊工作量报表', t:'10:24', color:'#16A34A'},
  {who:'AI 助手', act:'生成字段注释', obj:'dwd_visit_fee_detail', t:'09:58', color:'#7C3AED'},
  {who:'林晓', act:'提交质量规则', obj:'费用金额非空校验', t:'09:31', color:'#2563EB'},
  {who:'系统', act:'完成元数据同步', obj:'HIS · 32 张表', t:'08:00', color:'#0D9488'}
];
const ASSETS = [
  {id:'a1', name:'门诊工作量报表', code:'RPT-OP-001', domain:'运营管理', owner:'陈志远', quality:98, status:'已发布', updated:'2026-11-02 09:21', layer:'ADS'},
  {id:'a2', name:'患者主索引', code:'AST-0001', domain:'患者服务', owner:'王管家', quality:96, status:'已发布', updated:'2026-10-30 14:02', layer:'DWD'},
  {id:'a3', name:'就诊记录', code:'AST-0002', domain:'临床诊疗', owner:'王管家', quality:94, status:'已发布', updated:'2026-10-30 11:20', layer:'DWD'},
  {id:'a4', name:'住院费用明细', code:'AST-0003', domain:'财务结算', owner:'李分析', quality:91, status:'待发布', updated:'2026-10-29 17:40', layer:'DWD'},
  {id:'a5', name:'药品目录', code:'AST-0004', domain:'临床诊疗', owner:'王管家', quality:99, status:'已发布', updated:'2026-10-29 10:12', layer:'DIM'},
  {id:'a6', name:'收入日报', code:'RPT-FIN-002', domain:'财务结算', owner:'李分析', quality:88, status:'草稿', updated:'2026-10-28 16:05', layer:'ADS'},
  {id:'a7', name:'科室成本核算', code:'RPT-FIN-003', domain:'运营管理', owner:'陈志远', quality:85, status:'待发布', updated:'2026-10-28 09:33', layer:'DWS'},
  {id:'a8', name:'检验结果', code:'AST-0005', domain:'临床诊疗', owner:'林晓', quality:93, status:'已发布', updated:'2026-10-27 15:48', layer:'ODS'}
];
const META_TYPES = [
  {code:'TABLE', name:'数据表', icon:'db'},
  {code:'VIEW', name:'视图', icon:'layers'},
  {code:'FILE', name:'文件', icon:'doc'},
  {code:'API', name:'API', icon:'link'},
  {code:'REPORT', name:'报表', icon:'target'}
];
const META_SAMPLES = {
  VIEW: [
    {name:'v_patient_visit', cn:'患者就诊视图', source:'HIS', time:'2026-11-01 10:20'},
    {name:'v_fee_summary', cn:'费用汇总视图', source:'HIS', time:'2026-11-01 10:20'}
  ],
  FILE: [
    {name:'门诊工作量报表.xlsx', cn:'运营月报', source:'文件上传', time:'2026-10-30 16:40'},
    {name:'三级公立医院绩效考核.pdf', cn:'考核指标', source:'文件上传', time:'2026-10-28 09:12'}
  ],
  API: [
    {name:'/api/v1/patients', cn:'患者主索引查询', source:'网关', time:'2026-11-02 08:00'},
    {name:'/api/v1/visits', cn:'就诊记录查询', source:'网关', time:'2026-11-02 08:00'}
  ],
  REPORT: [
    {name:'门诊工作量报表', cn:'RPT-OP-001', source:'报表体系', time:'2026-11-02 09:21'},
    {name:'收入日报', cn:'RPT-FIN-002', source:'报表体系', time:'2026-11-01 17:40'}
  ]
};
const META = {
  his: {name:'HIS 生产库', schemas:[
    {key:'ods', name:'ods_his_src', count:32, tables:[
      {name:'ods_his_oe_orderdetail', cn:'医嘱费用明细', cols:18, layer:'ODS', quality:96, comment:'贴源层，保留 HIS 原始字段'},
      {name:'ods_his_oe_order', cn:'医嘱主表', cols:22, layer:'ODS', quality:95, comment:'贴源层，按就诊号关联'},
      {name:'ods_his_pa_adm', cn:'患者就诊', cols:31, layer:'ODS', quality:97, comment:'贴源层，住院就诊记录'},
      {name:'ods_his_pa_pat', cn:'患者基本信息', cols:26, layer:'ODS', quality:98, comment:'贴源层，患者主索引基础'},
      {name:'ods_his_oe_recipe', cn:'医嘱处方', cols:17, layer:'ODS', quality:93, comment:'贴源层，处方与用法用量'},
      {name:'ods_his_pa_visit', cn:'门诊就诊', cols:24, layer:'ODS', quality:94, comment:'贴源层，门诊挂号与就诊'},
      {name:'ods_his_lab_result', cn:'检验结果', cols:29, layer:'ODS', quality:92, comment:'贴源层，检验指标结果'},
      {name:'ods_his_bill_detail', cn:'收费明细', cols:21, layer:'ODS', quality:95, comment:'贴源层，收费项目与金额'}
    ]},
    {key:'dwd', name:'dwd', count:18, tables:[
      {name:'dwd_visit_fee_detail', cn:'就诊费用明细', cols:24, layer:'DWD', quality:94, comment:'按就诊聚合的费用明细'},
      {name:'dwd_visit_order', cn:'就诊医嘱', cols:20, layer:'DWD', quality:92, comment:'医嘱标准化后的明细'}
    ]},
    {key:'dws', name:'dws', count:9, tables:[
      {name:'dws_outpatient_visit_agg', cn:'门诊就诊汇总', cols:28, layer:'DWS', quality:96, comment:'按科室/日期汇总'}
    ]},
    {key:'ads', name:'ads', count:6, tables:[
      {name:'ads_outpatient_workload', cn:'门诊工作量', cols:12, layer:'ADS', quality:98, comment:'面向报表的宽表'}
    ]}
  ]},
  lis: {name:'LIS 检验库', schemas:[
    {key:'ods', name:'ods_lis', count:14, tables:[
      {name:'ods_lis_report', cn:'检验报告', cols:19, layer:'ODS', quality:93, comment:'贴源层，检验报告主表'},
      {name:'ods_lis_result', cn:'检验结果明细', cols:23, layer:'ODS', quality:91, comment:'贴源层，指标结果'}
    ]}
  ]}
};
const QUALITY_RULES = [
  {name:'费用金额非空校验', table:'dwd_visit_fee_detail', type:'完整性', status:'通过', score:99.2, last:'2026-11-02 08:00', color:'green'},
  {name:'住院号唯一性', table:'dwd_visit_order', type:'唯一性', status:'未通过', score:82.4, last:'2026-11-02 08:00', color:'red'},
  {name:'性别枚举值校验', table:'ods_his_pa_pat', type:'有效性', status:'通过', score:100, last:'2026-11-02 08:00', color:'green'},
  {name:'费用与明细一致性', table:'ads_outpatient_workload', type:'一致性', status:'待执行', score:0, last:'—', color:'gray'},
  {name:'就诊日期及时性', table:'dwd_visit_fee_detail', type:'及时性', status:'通过', score:96.8, last:'2026-11-01 08:00', color:'green'}
];
const AI_TASKS = [
  {id:'t1', type:'报表开发', color:'#2563EB', bg:'#EFF6FF', obj:'门诊工作量报表', time:'2026-11-02 09:21', status:'待复核', pct:92, conf:0.92, active:true,
    title:'根据需求生成「门诊工作量报表」SQL', sub:'任务类型：报表开发 · 输入：需求 + top20 表结构 + 相似报表口径',
    suggestion:'SELECT dept_id, COUNT(DISTINCT visit_id) AS visit_cnt, SUM(fee_amount) AS amount, stat_date FROM dws_outpatient_visit_agg WHERE stat_date = #{bizDate} GROUP BY dept_id, stat_date',
    evidence:['相似报表 3 张','指标口径命中','历史采纳 12 次'], checks:['表名均在元数据中','仅 SELECT 只读','试执行 50 行成功','结果列 4 列匹配']},
  {id:'t2', type:'中文注释', color:'#7C3AED', bg:'#F5F3FF', obj:'metadata_column · 32 列', time:'2026-11-02 09:24', status:'执行中 68%', pct:68, conf:0.88,
    title:'为 metadata_column 生成中文注释', sub:'任务类型：中文注释 · 输入：字段名 + 类型 + 样本值 + 同名字段',
    suggestion:'费用金额：患者在本次就诊中产生的费用合计（含药品、检查、治疗），单位：元；与收费明细表 fee_amount 字段口径一致。',
    evidence:['同名字段 12 个','标准术语库命中','历史采纳 38 次'], checks:['与字段字典一致','长度 ≤ 30 字','未包含敏感信息','术语命中 2 项']},
  {id:'t3', type:'业务域分类', color:'#0D9488', bg:'#F0FDFA', obj:'32 张表 · 4 个主题域', time:'2026-11-02 09:24', status:'待复核', pct:88, conf:0.86,
    title:'为 32 张表分配业务域与字典域', sub:'任务类型：业务域分类 · 输入：表名 + 注释 + schema + 现有主题域',
    suggestion:'门诊工作量、就诊汇总等 12 张表归入「运营管理」；检验报告、检验结果归入「临床诊疗」；其中 3 张码表标记为字典域并落标准映射。',
    evidence:['主题域词典 1,284 条','同类表样本 24 个'], checks:['主题域在枚举内','字典表已识别 3 张','置信度均 ≥ 0.85']},
  {id:'t4', type:'字段分类分级', color:'#16A34A', bg:'#F0FDF4', obj:'118 个字段', time:'2026-11-02 09:24', status:'已完成', pct:96, conf:0.94,
    title:'为 118 个字段做分类分级', sub:'任务类型：字段分级 · 输入：字段名 + 类型 + 脱敏样本 + 命中规则',
    suggestion:'身份证号、手机号、住址等 18 个字段定为 restricted；姓名、就诊号等 42 个字段定为 confidential；其余为 internal。',
    evidence:['敏感规则命中 31 次','同级字段历史 96 条'], checks:['五级枚举合法','18 个字段需双人复核','脱敏样本已遮蔽']},
  {id:'t5', type:'血缘解析', color:'#DC2626', bg:'#FEF2F2', obj:'dws_outpatient_visit_agg', time:'2026-11-02 09:24', status:'失败', pct:0, conf:0.61,
    title:'解析 dws_outpatient_visit_agg 的 ETL 血缘', sub:'任务类型：血缘识别 · 输入：SQL + 80 表结构 + 指针提示',
    suggestion:'未解析成功：SQL 中包含存储过程调用，当前解析器不支持；已回退到 AI 兜底，等待人工确认。',
    evidence:['解析器版本 v1.2','AI 兜底置信度 0.61'], checks:['存储过程调用 1 处','建议人工标注 2 条边']}
];
const FEEDBACK = [
  {time:'2026-11-02 09:12', task:'中文注释', target:'dwd_visit_fee_detail.amount', action:'修改后采纳', who:'林晓', reason:'补充“不含医保统筹”'},
  {time:'2026-11-02 08:40', task:'资产分类', target:'ads_revenue_daily', action:'采纳', who:'陈志远', reason:''},
  {time:'2026-11-01 17:22', task:'字段分级', target:'ods_his_pa_pat.id_card', action:'驳回', who:'安全管理员', reason:'等级应为 restricted'},
  {time:'2026-11-01 16:05', task:'血缘解析', target:'dws_outpatient_visit_agg', action:'修改后采纳', who:'王管家', reason:'补充 ODS 中间表'}
];
const LINEAGE_SEARCH = [
  {kw:['医嘱号','医嘱','order_no'], type:'字段', name:'医嘱号', code:'dwd_visit_order.order_no', layer:'DWD', node:'dwd:1',
   reports:['门诊工作量报表','收入日报'], tables:['dwd_visit_fee_detail','ods_his_oe_order','HIS.OE_Order']},
  {kw:['医嘱号','医嘱'], type:'字段', name:'医嘱号', code:'ods_his_oe_order.order_no', layer:'ODS', node:'ods:1',
   reports:['门诊工作量报表'], tables:['dwd_visit_order','HIS.OE_Order']},
  {kw:['费用金额','费用','fee_amount'], type:'字段', name:'费用金额', code:'dwd_visit_fee_detail.fee_amount', layer:'DWD', node:'dwd:0',
   reports:['门诊工作量报表','收入日报'], tables:['ads_outpatient_workload','dws_outpatient_visit_agg','ods_his_oe_orderdetail']},
  {kw:['门诊工作量','工作量'], type:'报表', name:'门诊工作量报表', code:'RPT-OP-001', layer:'REPORT', node:'report:0',
   reports:['门诊工作量报表'], tables:['ads_outpatient_workload','dws_outpatient_visit_agg','dwd_visit_fee_detail','ods_his_oe_orderdetail','HIS.OE_OrderDetail']},
  {kw:['医嘱主表','医嘱'], type:'表', name:'医嘱主表', code:'ods_his_oe_order', layer:'ODS', node:'ods:1',
   reports:['门诊工作量报表'], tables:['dwd_visit_order','HIS.OE_Order']}
];
function searchLineage(q){
  const kw = q.trim().toLowerCase();
  if(!kw) return [];
  return LINEAGE_SEARCH.filter(x => x.kw.some(k => k.toLowerCase().includes(kw) || kw.includes(k.toLowerCase()))).slice(0,6);
}

const DICT_TYPES = [
  {code:'asset_type', name:'资产类型', count:8, remark:'资产目录的分类下拉'},
  {code:'ticket_status', name:'工单状态', count:5, remark:'工单流转状态'},
  {code:'security_level', name:'安全等级', count:5, remark:'字段分级与数据权限'},
  {code:'quality_rule_type', name:'质量规则类型', count:6, remark:'完整性 / 唯一性等'},
  {code:'lineage_node_type', name:'血缘节点类型', count:7, remark:'报表 / 表 / 视图等'}
];
const DICT_DATA = {
  asset_type:[
    {label:'数据表', value:'TABLE', sort:1, def:true, status:1},
    {label:'视图', value:'VIEW', sort:2, def:false, status:1},
    {label:'报表', value:'REPORT', sort:3, def:false, status:1},
    {label:'存储过程', value:'PROCEDURE', sort:4, def:false, status:1},
    {label:'接口', value:'API', sort:5, def:false, status:0}
  ],
  ticket_status:[
    {label:'待处理', value:'PENDING', sort:1, def:true, status:1},
    {label:'处理中', value:'PROCESSING', sort:2, def:false, status:1},
    {label:'已完成', value:'DONE', sort:3, def:false, status:1},
    {label:'已关闭', value:'CLOSED', sort:4, def:false, status:1}
  ],
  security_level:[
    {label:'公开', value:'public', sort:1, def:false, status:1},
    {label:'内部', value:'internal', sort:2, def:true, status:1},
    {label:'内部敏感', value:'confidential', sort:3, def:false, status:1},
    {label:'重要数据', value:'restricted', sort:4, def:false, status:1},
    {label:'核心数据', value:'critical', sort:5, def:false, status:1}
  ],
  quality_rule_type:[
    {label:'完整性', value:'COMPLETENESS', sort:1, def:false, status:1},
    {label:'唯一性', value:'UNIQUENESS', sort:2, def:false, status:1},
    {label:'有效性', value:'VALIDITY', sort:3, def:false, status:1},
    {label:'一致性', value:'CONSISTENCY', sort:4, def:false, status:1}
  ],
  lineage_node_type:[
    {label:'报表', value:'REPORT', sort:1, def:false, status:1},
    {label:'数据表', value:'TABLE', sort:2, def:true, status:1},
    {label:'视图', value:'VIEW', sort:3, def:false, status:1},
    {label:'ETL 作业', value:'ETL_JOB', sort:4, def:false, status:1}
  ]
};

const LINEAGE = {
  lanes: [
    {key:'report', name:'报表', en:'REPORT', color:'#EC4899', bg:'#FDF2F8'},
    {key:'ads', name:'ADS 应用层', en:'ADS', color:'#7C3AED', bg:'#F5F3FF'},
    {key:'dws', name:'DWS 汇总层', en:'DWS', color:'#2563EB', bg:'#EFF6FF'},
    {key:'dwd', name:'DWD 明细层', en:'DWD', color:'#0D9488', bg:'#F0FDFA'},
    {key:'ods', name:'ODS 贴源层', en:'ODS', color:'#D97706', bg:'#FFFBEB'},
    {key:'src', name:'源库 HIS', en:'SOURCE', color:'#64748B', bg:'#F1F5F9'}
  ],
  nodes: {
    report:[
      {id:'report:0', title:'门诊工作量报表', meta:'口径：费用金额', cn:true, layer:'REPORT', color:'#EC4899'},
      {id:'report:1', title:'收入日报', meta:'指标：总收入', cn:true, layer:'REPORT', color:'#EC4899'}
    ],
    ads:[
      {id:'ads:0', title:'ads_outpatient_workload', meta:'amount · 12 字段', layer:'ADS', color:'#7C3AED'},
      {id:'ads:1', title:'ads_revenue_daily', meta:'total_income', layer:'ADS', color:'#7C3AED'}
    ],
    dws:[ {id:'dws:0', title:'dws_outpatient_visit_agg', meta:'fee_amount · 28 字段', layer:'DWS', color:'#2563EB'} ],
    dwd:[
      {id:'dwd:0', title:'dwd_visit_fee_detail', meta:'fee_amount', layer:'DWD', color:'#0D9488'},
      {id:'dwd:1', title:'dwd_visit_order', meta:'order_amount', layer:'DWD', color:'#0D9488'}
    ],
    ods:[
      {id:'ods:0', title:'ods_his_oe_orderdetail', meta:'amount', layer:'ODS', color:'#D97706'},
      {id:'ods:1', title:'ods_his_oe_order', meta:'total_amount', layer:'ODS', color:'#D97706'}
    ],
    src:[
      {id:'src:0', title:'HIS.OE_OrderDetail', meta:'Amount', layer:'SOURCE', color:'#64748B'},
      {id:'src:1', title:'HIS.OE_Order', meta:'TotalAmount', layer:'SOURCE', color:'#64748B'}
    ]
  },
  edges: [
    ['report:0','ads:0',true], ['report:1','ads:1',false], ['ads:0','dws:0',true], ['ads:1','dws:0',false],
    ['dws:0','dwd:0',true], ['dwd:1','ods:0',false], ['dwd:0','ods:0',true], ['ods:0','src:0',true], ['ods:1','src:1',false]
  ],
  details: {
    'report:0': {title:'门诊工作量报表', sub:'报表 · 费用金额', sql:'SELECT dept_id, visit_cnt, amount, stat_date\nFROM ads_outpatient_workload\nWHERE stat_date = #{bizDate}', impacts:[['下游报表','0 张'],['受影响字段','1 个'],['数据服务 API','1 个']], chain:[['费用金额','报表列','#EC4899'],['amount','ADS','#7C3AED'],['fee_amount','DWS','#2563EB'],['Amount','HIS 源库','#64748B']]},
    'ads:0': {title:'ads_outpatient_workload', sub:'ADS · 应用层宽表', sql:'INSERT INTO ads_outpatient_workload\n  (dept_id, visit_cnt, amount, stat_date)\nSELECT dept_id,\n       COUNT(DISTINCT visit_id),\n       SUM(fee_amount),\n       stat_date\nFROM dws_outpatient_visit_agg\nWHERE stat_date = #{bizDate}\nGROUP BY dept_id, stat_date;', impacts:[['下游报表','3 张'],['受影响字段','12 个'],['数据服务 API','2 个']], chain:[['amount','ADS','#7C3AED'],['fee_amount','DWS','#2563EB'],['fee_amount','DWD','#0D9488'],['Amount','HIS 源库','#64748B']]},
    'dws:0': {title:'dws_outpatient_visit_agg', sub:'DWS · 汇总层', sql:'INSERT INTO dws_outpatient_visit_agg\nSELECT v.dept_id, v.visit_id,\n       SUM(f.fee_amount) AS fee_amount,\n       v.stat_date\nFROM dwd_visit_fee_detail f\nJOIN dwd_visit_order o ON o.visit_id = f.visit_id\nGROUP BY v.dept_id, v.visit_id, v.stat_date;', impacts:[['下游报表','3 张'],['受影响字段','12 个'],['数据服务 API','2 个']], chain:[['fee_amount','DWS','#2563EB'],['fee_amount','DWD','#0D9488'],['amount','ODS','#D97706'],['Amount','HIS 源库','#64748B']]},
    'dwd:0': {title:'dwd_visit_fee_detail', sub:'DWD · 明细层', sql:'INSERT INTO dwd_visit_fee_detail\nSELECT o.visit_id, o.dept_id,\n       d.amount AS fee_amount,\n       o.order_time\nFROM ods_his_oe_order o\nJOIN ods_his_oe_orderdetail d\n  ON d.order_id = o.order_id;', impacts:[['下游报表','4 张'],['受影响字段','18 个'],['数据服务 API','3 个']], chain:[['fee_amount','DWD','#0D9488'],['amount','ODS','#D97706'],['Amount','HIS 源库','#64748B']]},
    'ods:0': {title:'ods_his_oe_orderdetail', sub:'ODS · 贴源层', sql:'-- 贴源同步（DataX / CDC）\nSELECT * FROM HIS.OE_OrderDetail\nWHERE UpdateDate >= #{lastSync};', impacts:[['下游报表','4 张'],['受影响字段','22 个'],['数据服务 API','3 个']], chain:[['amount','ODS','#D97706'],['Amount','HIS 源库','#64748B']]},
    'src:0': {title:'HIS.OE_OrderDetail', sub:'SOURCE · 源库', sql:'-- 源系统表（只读）\nSELECT OrderID, OrderDetailID,\n       Amount, UpdateDate\nFROM OE_OrderDetail;', impacts:[['下游报表','4 张'],['受影响字段','24 个'],['数据服务 API','3 个']], chain:[['Amount','HIS 源库','#64748B']]}
  }
};

/* ------------------------------ helpers ------------------------------ */
function tag(text, kind='gray'){ return `<span class="tag ${kind}">${text}</span>`; }
function statusTag(s){
  const map = {'已发布':'green','待发布':'amber','草稿':'gray','通过':'green','未通过':'red','待执行':'gray','待复核':'amber','已完成':'green','失败':'red','执行中 68%':'violet'};
  return tag(s, map[s] || 'gray');
}
function sparkline(data, color, w=88, h=28){
  const mx = Math.max(...data), mn = Math.min(...data);
  const pts = data.map((v,i)=>[i*(w/(data.length-1)), h-4-((v-mn)/Math.max(1,mx-mn))*(h-8)]);
  const d = 'M' + pts.map(p=>`${p[0].toFixed(1)} ${p[1].toFixed(1)}`).join(' L');
  return `<svg class="spark" width="${w}" height="${h}" viewBox="0 0 ${w} ${h}"><path d="${d}" fill="none" stroke="${color}" stroke-width="1.8" stroke-linecap="round"/><circle cx="${pts[pts.length-1][0]}" cy="${pts[pts.length-1][1]}" r="2.4" fill="${color}"/></svg>`;
}
function areaChart(values, color, labels, opts={}){
  const compact=!!opts.compact;
  const w=780,h=compact?140:210,padL=compact?8:44,padB=compact?10:26,padT=compact?8:10,padR=compact?8:10;
  const gw=w-padL-padR, gh=h-padB-padT;
  const minV=Math.min(...values), maxV=Math.max(...values);
  const span0=Math.max(1, maxV-minV);
  const base=Math.pow(10, Math.floor(Math.log10(span0/4)));
  const step=[1,2,5,10].map(k=>k*base).find(s=>span0/s<=5) || base*10;
  const min=Math.floor(minV/step)*step, max=Math.ceil(maxV/step)*step;
  const ticks=Math.max(2, Math.round((max-min)/step));
  const pts=values.map((v,i)=>[padL+i*gw/(values.length-1), padT+gh-((v-min)/(max-min))*gh]);
  const line='M'+pts.map(p=>`${p[0].toFixed(1)} ${p[1].toFixed(1)}`).join(' L');
  const area=line+` L${pts[pts.length-1][0].toFixed(1)} ${padT+gh} L${padL} ${padT+gh} Z`;
  let grid='';
  for(let i=0;i<=ticks;i++){
    const y=padT+gh-i*gh/ticks, val=min+i*step;
    grid+=`<line x1="${padL}" y1="${y}" x2="${w-padR}" y2="${y}" stroke="#EEF1F6"/>`+(compact?'':`<text x="${padL-8}" y="${y+3}" text-anchor="end" font-size="9" fill="#94A3B8">${val}</text>`);
  }
  const xl=compact?'':labels.map((l,i)=>`<text x="${padL+i*gw/(labels.length-1)}" y="${h-8}" text-anchor="middle" font-size="9.5" fill="#94A3B8">${l}</text>`).join('');
  const hp=pts[Math.min(9,pts.length-1)];
  return `<svg viewBox="0 0 ${w} ${h}" width="100%" height="${compact?140:210}" preserveAspectRatio="none" style="display:block">
    ${grid}<path d="${area}" fill="url(#grad-${color.replace('#','')})"/><path d="${line}" fill="none" stroke="${color}" stroke-width="2.2" stroke-linejoin="round"/>
    <circle cx="${hp[0]}" cy="${hp[1]}" r="4" fill="#fff" stroke="${color}" stroke-width="2"/>${xl}
    <defs><linearGradient id="grad-${color.replace('#','')}" x1="0" y1="0" x2="0" y2="1">
      <stop offset="0%" stop-color="${color}" stop-opacity=".18"/><stop offset="100%" stop-color="${color}" stop-opacity="0"/></linearGradient></defs></svg>`;
}
function donut(pct, size=126, color='url(#dgrad)'){
  const r=48, c=2*Math.PI*r, off=c*(1-pct);
  return `<svg width="${size}" height="${size}" viewBox="0 0 120 120">
    <circle cx="60" cy="60" r="${r}" fill="none" stroke="#EDF1F7" stroke-width="12"/>
    <circle cx="60" cy="60" r="${r}" fill="none" stroke="${color}" stroke-width="12" stroke-linecap="round"
      stroke-dasharray="${c}" stroke-dashoffset="${off}" transform="rotate(-90 60 60)"/>
    <text x="60" y="58" text-anchor="middle" font-size="22" font-weight="700" fill="#0F172A">${Math.round(pct*100)}%</text>
    <text x="60" y="76" text-anchor="middle" font-size="9.5" fill="#94A3B8">已覆盖</text>
    <defs><linearGradient id="dgrad" x1="0" y1="0" x2="1" y2="1"><stop offset="0%" stop-color="#2563EB"/><stop offset="100%" stop-color="#0D9488"/></linearGradient></defs></svg>`;
}
function toast(msg, kind='ok'){
  const box = document.body;
  const el = document.createElement('div');
  el.className = 'toast';
  el.innerHTML = (kind==='ok' ? icon('check',14) : icon('info',14)) + `<span>${msg}</span>`;
  let t = $('.toasts'); if(!t){ t=document.createElement('div'); t.className='toasts'; box.appendChild(t); }
  t.appendChild(el); setTimeout(()=>{ el.style.opacity='0'; el.style.transform='translateY(6px)'; setTimeout(()=>el.remove(),200); }, 2400);
}
function persist(){ localStorage.setItem('dam-ui', JSON.stringify({light:state.sidebarLight, compact:state.compact, collapsed:state.collapsed})); }
function go(route){ location.hash = '#/' + route; }

/* ------------------------------ shell ------------------------------ */
function sidebar(){
  const items = NAV.map(g=>`
    <div class="nav-group">${g.group}</div>
    ${g.items.map(it=>`
      <a class="nav-item ${state.route===it.key?'is-active':''}" href="#/${it.key}" title="${it.label}">
        ${icon(it.icon,16)}<span>${it.label}</span>${it.tag?`<em class="new">${it.tag}</em>`:''}
      </a>`).join('')}
  `).join('');
  return `<aside class="sidebar">
    <div class="brand" title="数据资产管理平台">
      <div class="brand-mark">DA</div>
      <div class="brand-text"><div class="brand-title">数据资产管理平台</div><div class="brand-sub">DATA ASSET PLATFORM</div></div>
    </div>
    <nav class="nav">${items}
      <div class="nav-group">原型</div>
      <a class="nav-item ${state.route==='design'?'is-active':''}" href="#/design" title="设计规范">${icon('layout',16)}<span>设计规范</span></a>
    </nav>
    <div class="sidebar-foot" data-act="toast" data-msg="个人中心（原型演示）">
      <div class="avatar">陈</div>
      <div class="who"><b>陈志远</b><i>信息中心 · 管理员</i></div>
      ${icon('down',14)}
    </div>
  </aside>`;
}
function header(){
  const page = TITLES[state.route] || '总览';
  return `<header class="header">
    <button class="icon-btn" data-act="toggle-collapse" title="收起/展开侧栏">${icon('menu',18)}</button>
    <div class="crumb"><span>${CRUMB[state.route]||'数据治理'}</span>${icon('right',12)}<b>${page}</b></div>
    <div class="search" data-act="focus-search">
      ${icon('search',14)}<input id="globalSearch" placeholder="搜索资产 / 表 / 字段 / 指标" value="${state.catalog.q||''}"/><kbd>Ctrl K</kbd>
    </div>
    <button class="ai-btn" data-act="go-ai">${icon('spark',14)}AI 助手</button>
    <button class="icon-btn bell" data-act="notify" title="通知">${icon('bell',18)}<i class="dot"></i></button>
    <div class="user" data-act="toast" data-msg="账号菜单（原型演示）">
      <div class="avatar">陈</div><div class="meta"><b>陈志远</b><i>管理员</i></div>${icon('down',14)}
    </div>
  </header>`;
}
function pageHead(title, sub, actions=''){
  return `<div class="page-head"><h1>${title}</h1><div class="sub">${sub}</div><div class="actions">${actions}</div></div>`;
}
function insight(){
  return `<div class="insight">${icon('spark',16)}
    <div class="txt"><b>AI 洞察</b>近 7 天新增 3 张 ADS 表未纳入血缘，涉及 2 张核心报表；另有 12 个字段缺少中文注释。</div>
    <div class="link" data-act="go-ai">查看建议 ${icon('right',12)}</div></div>`;
}
function kpiCards(){
  const list = KPI_SETS[state.range] || KPI_SETS['7'];
  return `<div class="grid g4">${list.map(k=>`
    <div class="card kpi">
      <div class="top"><div class="kico" style="background:${k.bg};color:${k.color}">${icon(k.ic||'grid',16)}</div><div class="label">${k.label}</div></div>
      <div class="val">${k.val}<span class="delta" style="color:${k.color}">${k.delta}</span><span class="note">${k.note}</span></div>
      ${sparkline(k.spark, k.color)}
    </div>`).join('')}</div>`;
}
function domainBars(){
  const mx = Math.max(...DOMAINS.map(d=>d.val));
  return DOMAINS.map(d=>`<div class="bar-row"><div class="name">${d.name}</div>
    <div class="track"><i style="width:${(d.val/mx*100).toFixed(1)}%;background:${d.color}"></i></div>
    <div class="num">${d.val}</div></div>`).join('');
}
function todoList(){
  return TODOS.map(t=>`<div class="todo" data-act="toast" data-msg="打开待办：${t.title}">
    <span class="tl-dot" style="background:${t.color}"></span>
    <div class="info"><b>${t.title}</b><span>${t.sub}</span></div>
    <span class="n" style="color:${t.color};background:${t.bg}">${t.n}</span></div>`).join('');
}
function activityList(){
  return `<div class="timeline">${ACTIVITIES.map(a=>`
    <div class="tl-item"><span class="tl-dot" style="background:${a.color}"></span>
      <div class="tl-body"><div class="line1"><b>${a.who}</b> ${a.act}</div><div class="obj">${a.obj}</div></div>
      <div class="tl-time">${a.t}</div></div>`).join('')}</div>`;
}

/* ------------------------------ views ------------------------------ */
function viewDashboard(){
  return `${pageHead('总览','数据资产与治理全景',`
      <div class="seg">${['7','30','90'].map(r=>`<button class="${state.range===r?'on':''}" data-act="range" data-v="${r}">近 ${r} 天</button>`).join('')}</div>
      <button class="btn" data-act="toast" data-msg="已导出治理报告（原型演示）">${icon('download',14)}导出报告</button>`)}
    ${insight()}
    ${kpiCards()}
    <div class="grid row2 mt">
      <div class="card">
        <div class="card-head"><h3>资产增长与质量趋势</h3><span class="sub">按日统计 · 全部主题域</span>
          <div class="right"><div class="seg"><button class="on">资产数</button><button data-act="toast" data-msg="切换质量分（原型演示）">质量分</button></div></div></div>
        <div class="card-body">${areaChart([820,880,860,960,1010,1080,1050,1140,1200,1240,1268,1286],'#2563EB',['10-22','10-24','10-26','10-28','10-30','11-01'])}</div>
      </div>
      <div class="card">
        <div class="card-head"><h3>治理待办</h3><span class="right sub">6 项</span></div>
        <div class="card-body" style="padding-top:12px">${todoList()}</div>
      </div>
    </div>
    <div class="grid row3 mt">
      <div class="card"><div class="card-head"><h3>主题域资产分布</h3><span class="sub">Top 5</span></div>
        <div class="card-body">${domainBars()}</div></div>
      <div class="card"><div class="card-head"><h3>血缘覆盖情况</h3></div>
        <div class="card-body" style="display:flex;gap:18px;align-items:center">
          <div style="flex:0 0 126px">${donut(0.78)}</div>
          <div style="font-size:11.5px;color:var(--sub);line-height:2.4">
            <div>${icon('link',12)} 已覆盖 <b style="color:var(--ink)">1,003</b></div>
            <div style="color:var(--muted)">${icon('link',12)} 未覆盖 283</div>
            <div style="margin-top:6px;color:var(--muted)">本月新增血缘 <b style="color:var(--ink)">482</b> <span style="color:var(--success)">+18.6%</span></div>
          </div>
        </div></div>
      <div class="card"><div class="card-head"><h3>最近动态</h3></div><div class="card-body">${activityList()}</div></div>
    </div>`;
}

function viewCatalog(){
  const q = (state.catalog.q||'').toLowerCase();
  const rows = ASSETS.filter(a=>(!q || (a.name+a.code+a.owner).toLowerCase().includes(q)) && (state.catalog.cat==='all' || a.domain===state.catalog.cat));
  return `${pageHead('资产目录','统一检索、发布与血缘入口',`
      <button class="btn" data-act="toast" data-msg="新建资产（原型演示）">${icon('plus',14)}新建资产</button>
      <button class="btn primary" data-act="toast" data-msg="导入资产（原型演示）">${icon('upload',14)}导入</button>`)}
    <div class="card"><div class="card-body" style="padding-bottom:0">
      <div style="display:flex;gap:10px;align-items:center;flex-wrap:wrap">
        <div class="search" style="margin:0;width:280px">${icon('search',14)}<input id="catalogSearch" placeholder="搜索名称 / 编码 / 负责人" value="${state.catalog.q||''}"/></div>
        <div class="seg">${['all','患者服务','临床诊疗','运营管理','财务结算'].map(c=>`<button class="${state.catalog.cat===c?'on':''}" data-act="cat" data-v="${c}">${c==='all'?'全部':c}</button>`).join('')}</div>
        <button class="btn ghost" data-act="toast" data-msg="更多筛选（原型演示）">${icon('filter',14)}筛选</button>
        <span style="margin-left:auto;color:var(--muted);font-size:11px">共 ${rows.length} 条</span>
      </div>
      <div style="height:12px"></div>
    </div>
    <div class="card-body" style="padding-top:0">
      <table class="tbl"><thead><tr><th style="width:30%">资产名称</th><th>编码</th><th>主题域</th><th>层级</th><th>负责人</th><th>质量分</th><th>状态</th><th>更新时间</th></tr></thead>
      <tbody>${rows.map(a=>`<tr data-act="asset" data-id="${a.id}">
        <td><b>${a.name}</b></td><td class="mono">${a.code}</td><td>${a.domain}</td>
        <td>${tag(a.layer,'blue')}</td><td>${a.owner}</td>
        <td><div style="display:flex;align-items:center;gap:8px"><div class="qbar" style="width:64px"><i style="width:${a.quality}%;background:${a.quality>=95?'#16A34A':a.quality>=90?'#0D9488':'#D97706'}"></i></div><span>${a.quality}</span></div></td>
        <td>${statusTag(a.status)}</td><td style="color:var(--muted);font-size:11px">${a.updated}</td></tr>`).join('')}</tbody></table>
      ${rows.length===0?`<div class="empty">${icon('search',28)}<div>没有匹配的资产</div></div>`:''}
      <div style="display:flex;justify-content:space-between;align-items:center;padding:14px 4px 4px;color:var(--muted);font-size:11px">
        <span>第 1 / 12 页</span><div style="display:flex;gap:6px"><button class="btn sm" disabled>上一页</button><button class="btn sm">下一页</button></div></div>
    </div></div>`;
}

function viewMetadata(){
  const type = META_TYPES.find(x=>x.code===state.meta.type) || META_TYPES[0];
  const ds = META[state.meta.ds];
  const schema = ds.schemas.find(s=>s.key===state.meta.schema) || ds.schemas[0];
  const tree = Object.entries(META).map(([key,d])=>`
    <div class="tree-item ${state.meta.ds===key?'on':''}" data-act="meta-ds" data-v="${key}">${icon('db',14)}<span>${d.name}</span><span class="cnt">${d.schemas.reduce((n,s)=>n+s.count,0)}</span></div>
    ${state.meta.ds===key?`<div class="tree-sub">${d.schemas.map(s=>`
      <div class="tree-item ${state.meta.schema===s.key?'on':''}" data-act="meta-schema" data-v="${s.key}">${icon('folder',13)}<span>${s.name}</span><span class="cnt">${s.count}</span></div>`).join('')}</div>`:''}
  `).join('');
  const rail = `<aside class="meta-rail">
    <div class="rail-section"><div class="rail-head"><span>元数据类型</span></div>
      <div class="rail-list">${META_TYPES.map(x=>`<div class="tree-item ${state.meta.type===x.code?'on':''}" data-act="meta-type" data-v="${x.code}">
        ${icon(x.icon,14)}<span>${x.name}</span></div>`).join('')}</div></div>
    ${state.meta.type==='TABLE'?`<div class="rail-section"><div class="rail-head"><span>数据源</span></div><div class="rail-list">${tree}</div></div>`:''}
  </aside>`;
  const right = state.meta.type==='TABLE' ? `
      <div class="card">
        <div class="card-head"><h3>${schema.name}</h3><span class="sub">${schema.tables.length} 张表 · ${schema.count} 个对象</span>
          <div class="right"><span class="pill">${icon('layers',12)} ODS</span></div></div>
        <div class="card-body" style="padding-top:10px">
          <table class="tbl"><thead><tr><th>表名</th><th>中文名</th><th>字段数</th><th>分层</th><th>质量</th><th>注释</th><th></th></tr></thead>
          <tbody>${schema.tables.map(t=>`<tr data-act="meta-table" data-name="${t.name}">
            <td class="mono"><b>${t.name}</b></td><td>${t.cn}</td><td>${t.cols}</td><td>${tag(t.layer,'blue')}</td>
            <td><span style="color:${t.quality>=95?'var(--success)':t.quality>=90?'var(--accent)':'var(--warning)'};font-weight:600">${t.quality}</span></td>
            <td style="max-width:260px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;color:var(--muted)">${t.comment}</td>
            <td style="text-align:right"><button class="btn sm" data-act="ai-annotate">AI 注释</button></td></tr>`).join('')}</tbody></table>
          <div style="display:flex;justify-content:space-between;align-items:center;padding:14px 4px 4px;color:var(--muted);font-size:11px">
            <span>第 1 / 4 页 · 共 ${schema.count} 个对象</span>
            <div style="display:flex;gap:6px"><button class="btn sm" disabled>上一页</button><button class="btn sm">下一页</button></div>
          </div>
        </div>
      </div>` : `
      <div class="card">
        <div class="card-head"><h3>${type.name}</h3><span class="sub">该分类下的资产</span>
          <div class="right"><button class="btn sm" data-act="toast" data-msg="新增${type.name}（原型演示）">${icon('plus',12)}新增</button></div></div>
        <div class="card-body" style="padding-top:10px">
          <table class="tbl"><thead><tr><th>名称</th><th>说明</th><th>来源</th><th>更新时间</th><th></th></tr></thead>
          <tbody>${(META_SAMPLES[state.meta.type]||[]).map(x=>`<tr>
            <td class="mono"><b>${x.name}</b></td><td>${x.cn}</td><td>${x.source}</td><td style="color:var(--muted);font-size:11px">${x.time}</td>
            <td style="text-align:right"><button class="btn sm" data-act="toast" data-msg="查看详情（原型演示）">详情</button></td></tr>`).join('')}</tbody></table>
          <div style="padding:14px 4px 0;color:var(--muted);font-size:10.5px">分类切换只影响右侧列表，左侧「元数据类型」始终可见</div>
        </div>
      </div>`;
  return `${pageHead('元数据管理','按数据类型、数据源与分层查看元数据',`
      <button class="btn" data-act="toast" data-msg="同步元数据（原型演示）">${icon('refresh',14)}同步元数据</button>
      <button class="btn primary" data-act="ai-annotate">${icon('spark',14)}AI 生成注释</button>`)}
    <div class="meta-grid">${rail}${right}</div>`;
}

function viewLineage(){
  const sel = state.lineage.selected;
  const edges = LINEAGE.edges;
  const lanes = LINEAGE.lanes.map(l=>`
    <div class="lane-col">
      <div class="lane-head" style="background:${l.bg};color:${l.color}"><b>${l.name}</b><span>${l.en}</span></div>
      ${LINEAGE.nodes[l.key].map(n=>`
        <div class="node ${sel===n.id?'on':''}" data-act="node" data-id="${n.id}" style="--nc:${n.color}">
          <div class="t ${n.cn?'cn':''}">${n.title}</div><div class="m">${n.meta}</div>
          <span class="bullet"></span>
        </div>`).join('')}
    </div>`).join('');
  const nodeInfo = Object.values(LINEAGE.nodes).flat().find(n=>n.id===sel) || {title:'dws_outpatient_visit_agg', layer:'DWS'};
  const d = LINEAGE.details[sel] || {
    title: nodeInfo.title, sub: nodeInfo.layer,
    sql: '-- 该节点暂无解析结果\n-- 可通过「重新解析」或人工标注补齐',
    impacts: [['下游报表','—'],['受影响字段','—'],['数据服务 API','—']],
    chain: [[nodeInfo.title, nodeInfo.layer, '#94A3B8']]
  };
  const chain = d.chain.map((c,i)=>`<div class="chain-item"><span class="chain-dot" style="background:${c[2]}"></span>
      <b class="${/^[\x00-\x7F]+$/.test(c[0])?'':'cn'}" style="color:${i===0?'var(--ink)':'var(--sub)'}">${c[0]}</b><span>${c[1]}</span></div>`).join('');
  const impacts = d.impacts.map(x=>`<div class="impact-row"><span>${x[0]}</span><b style="color:var(--ink)">${x[1]}</b></div>`).join('');
  const flow = [['费用金额','报表列','#EC4899'],['amount','ads_outpatient_workload','#7C3AED'],['fee_amount','dws_outpatient_visit_agg','#2563EB'],['Amount','HIS.OE_OrderDetail','#64748B']];
  const q = state.lineage.q.trim();
  const hits = q ? searchLineage(q) : [];
  const searchPanel = `<div class="card search-panel">
    <div class="sp-row">
      <div class="search" style="flex:1;margin:0;width:auto">${icon('search',14)}
        <input id="lineageSearch" placeholder="搜索中文名 / 字段 / 报表，如：医嘱号、费用金额、门诊工作量" value="${q}"/></div>
      <button class="btn primary" data-act="lineage-search">搜索</button>
    </div>
    ${q ? `<div class="sp-results">${hits.length ? hits.map(h=>`
      <div class="sr-item" data-act="lineage-result" data-node="${h.node}">
        <div class="sr-icon">${icon(h.type==='报表'?'doc':'db',14)}</div>
        <div class="sr-main"><b>${h.name}</b><span class="code">${h.code}</span>
          <div class="meta">${h.type} · ${h.layer} · 相关报表：${h.reports.join('、')}</div></div>
        <div class="sr-counts"><span>报表 ${h.reports.length}</span><span>表 ${h.tables.length}</span></div>
        ${icon('right',12)}
      </div>`).join('') : `<div class="sr-empty">没有找到与「${q}」相关的血缘节点，试试「医嘱号」「费用金额」「门诊工作量」</div>`}</div>` : ''}
  </div>`;
  return `${pageHead('数据血缘','跨层字段级追溯 · 报表口径到源库',`
      <button class="btn" data-act="toast" data-msg="重新解析已提交（原型演示）">${icon('refresh',14)}重新解析</button>
      <button class="btn primary" data-act="toast" data-msg="导出图谱（原型演示）">${icon('download',14)}导出图谱</button>`)}
    ${searchPanel}
    <div class="card" style="margin-bottom:16px">
      <div class="lineage-toolbar">
        <div class="field"><label>分析对象</label><div class="select" data-act="toast" data-msg="切换分析对象（原型演示）"><span class="v">报表 · 门诊工作量报表</span>${icon('down',14)}</div></div>
        <div class="field"><label>字段</label><div class="select hl" data-act="toast" data-msg="切换字段（原型演示）"><span class="v">费用金额</span>${icon('down',14)}</div></div>
        <div class="field"><label>方向</label><div class="seg">${['up','down','both'].map((v,i)=>`<button class="${state.lineage.direction===v?'on':''}" data-act="dir" data-v="${v}">${['上游','下游','双向'][i]}</button>`).join('')}</div></div>
        <div class="field"><label>层级</label><div class="select" data-act="toast" data-msg="层级筛选（原型演示）"><span class="v">全部层级</span>${icon('down',14)}</div></div>
        <div style="margin-left:auto;display:flex;align-items:center;gap:10px">
          <span style="font-size:10.5px;color:var(--muted)">字段级</span>
          <button class="switch ${state.lineage.field?'on':''}" data-act="toggle-field" aria-label="字段级开关"></button>
        </div>
      </div>
    </div>
    <div class="card">
      <div class="canvas-wrap" id="canvasWrap">
        <svg class="edges" id="edges"></svg>
        <div class="lane-grid">${lanes}</div>
      </div>
      ${state.lineage.field?`<div class="map-strip">
        <div class="title">${icon('link',14)} 字段级映射 <span>4 跳 · 费用金额链路</span></div>
        <div class="map-flow">${flow.map((f,i)=>`
          <div class="map-step" style="--nc:${f[2]}"><b class="${/^[\x00-\x7F]+$/.test(f[0])?'':'cn'}">${f[0]}</b><span>${f[1]}</span></div>
          ${i<flow.length-1?`<div class="map-arrow">${icon('arrow',18)}<span>${['DIRECT','AGG(SUM)','DIRECT'][i]}</span></div>`:''}`).join('')}</div>
      </div>`:``}
      <div class="legend"><span class="k"><i class="ln"></i> 主链路（字段级已确认）</span><span class="k"><i class="ln dash"></i> 推断链路（待确认）</span>
        <span class="right">节点 ${Object.values(LINEAGE.nodes).flat().length} · 边 ${LINEAGE.edges.length} · 解析时间 2026-11-02 09:14</span></div>
    </div>
    <div class="grid detail-grid mt">
      <div class="card"><div class="card-head"><h3>转换逻辑</h3><span class="sub">${d.sub}</span></div>
        <div class="card-body"><div class="sqlbox">${d.sql.replace(/\n/g,'<br/>')}</div>
          <div style="display:flex;align-items:center;gap:10px;margin-top:12px;font-size:10.5px;color:var(--muted)">
            解析置信度 <div class="qbar" style="flex:1"><i style="width:96%;background:var(--success)"></i></div><b style="color:var(--success)">96%</b></div></div></div>
      <div class="card"><div class="card-head"><h3>影响分析</h3></div><div class="card-body">${impacts}
        <div style="margin-top:12px;background:var(--warning-bg);color:var(--warning);border-radius:7px;padding:8px 10px;font-size:9.5px">
          变更该字段将影响 2 张已发布报表，建议先评审</div></div></div>
      <div class="card"><div class="card-head"><h3>字段级链路</h3></div><div class="card-body"><div class="chain">${chain}</div>
        <div style="margin-top:12px">${tag('与字段字典一致','teal')}</div></div></div>
    </div>`;
}

function viewAI(){
  const t = AI_TASKS.find(x=>x.id===state.ai.task) || AI_TASKS[0];
  const tabs = [['queue','任务队列',AI_TASKS.length],['kb','知识库',''],['eval','评估看板',''],['feedback','反馈记录','']];
  const taskList = AI_TASKS.map(x=>`
    <div class="task ${t.id===x.id?'on':''}" data-act="ai-task" data-id="${x.id}" style="--tc:${x.color}">
      <div class="top"><span class="tag" style="color:${x.color};background:${x.bg}">${x.type}</span></div>
      <div class="obj">${x.obj}</div><div class="meta">${x.time}</div>
      <div class="foot"><span class="st" style="color:${x.color}">${x.status}</span>
        ${x.pct?`<div class="prog"><i style="width:${x.pct}%;background:${x.color}"></i></div><span class="pct">${x.pct}%</span>`:''}</div>
    </div>`).join('');
  const kb = [['领域词典','1,284 条','book','#2563EB'],['指标口径','96 条','target','#7C3AED'],['标准术语','412 条','doc','#0D9488'],['历史案例','542 条','layers','#D97706']]
    .map(k=>`<div class="kb-item" data-act="toast" data-msg="打开知识库：${k[0]}"><div class="kb-ico" style="color:${k[3]}">${icon(k[2],15)}</div>
      <div><b>${k[0]}</b><span>${k[1]}</span></div><span class="arrow">${icon('right',14)}</span></div>`).join('');
  const feedback = FEEDBACK.map(f=>`<tr><td style="color:var(--muted);font-size:11px">${f.time}</td><td>${tag(f.task,'blue')}</td>
    <td class="mono">${f.target}</td><td><b>${f.action}</b></td><td>${f.who}</td><td style="color:var(--muted)">${f.reason||'—'}</td></tr>`).join('');
  const evalView = `<div class="card"><div class="card-head"><h3>学习曲线</h3><span class="sub">建议采纳率 · 近 12 周</span></div>
      <div class="card-body">${areaChart([35,42,40,48,52,56,61,66,70,78,84,89],'#16A34A',['W1','W3','W5','W7','W9','W11'])}</div></div>
    <div class="grid g3 mt">${[['采纳率','89.2%','+6.4pp'],['修改率','8.6%','-3.1pp'],['回滚率','0.4%','-0.2pp']].map(m=>`
      <div class="card card-pad"><div style="font-size:11px;color:var(--muted)">${m[0]}</div><div class="metric"><b>${m[1]}</b><span>${m[2]}</span></div></div>`).join('')}</div>`;
  return `${pageHead('AI 工作台','任务 · 反馈 · 知识沉淀',`
      <button class="btn" data-act="toast" data-msg="打开评估集（原型演示）">${icon('target',14)}评估集 240</button>
      <button class="btn primary" data-act="toast" data-msg="新建 AI 任务（原型演示）">${icon('plus',14)}新建 AI 任务</button>`)}
    <div class="tabs">${tabs.map(([k,l,n])=>`<button class="tab ${state.ai.tab===k?'on':''}" data-act="ai-tab" data-v="${k}">${l}${n?`<span class="n">${n}</span>`:''}</button>`).join('')}</div>
    ${state.ai.tab==='queue'?`
    <div class="ai-grid">
      <div class="card"><div class="card-head"><h3>任务队列</h3><span class="right sub">全部类型</span></div>
        <div class="card-body" style="padding-top:12px">${taskList}</div></div>
      <div class="card"><div class="card-head"><h3>任务详情</h3><span class="right sub mono">#AI-20261102-0031</span></div>
        <div class="card-body">
          <div style="font-size:13px;font-weight:600">${t.title}</div>
          <div style="font-size:10px;color:var(--muted);margin:4px 0 14px">${t.sub}</div>
          <div class="suggest"><div class="h">${icon('spark',14)}AI 建议（置信度 ${t.conf||0.9}）</div>
            <div class="body">${t.suggestion}</div></div>
          <div style="margin-top:14px;font-size:11px;color:var(--sub);font-weight:600">依据</div>
          <div class="chips">${t.evidence.map((e,i)=>`<span class="chip" style="background:${['#EFF6FF','#F5F3FF','#F0FDFA'][i%3]};color:${['#2563EB','#7C3AED','#0D9488'][i%3]}">${e}</span>`).join('')}</div>
          <div style="margin-top:14px;font-size:11px;color:var(--sub);font-weight:600">人工修正</div>
          <textarea class="textarea" placeholder="在 AI 建议基础上修改…">${t.id==='t2'?'在 AI 建议基础上补充「不含医保统筹支付部分」…':''}</textarea>
          <div style="display:flex;gap:8px;margin-top:12px">
            <button class="btn primary" data-act="ai-accept" data-id="${t.id}">${icon('check',14)}确认并写入</button>
            <button class="btn" data-act="ai-modify" data-id="${t.id}">${icon('edit',14)}修改后采纳</button>
            <button class="btn ghost" data-act="ai-skip" data-id="${t.id}">跳过</button>
          </div>
          <div style="height:1px;background:var(--line);margin:16px 0 12px"></div>
          <div style="font-size:9.5px;color:var(--muted);margin-bottom:8px">本次反馈将写入样本库，用于提示词 v1.4 到 v1.5 的迭代评估</div>
          <div style="background:var(--surface-2);border-radius:8px;padding:10px 12px">
            <div style="font-size:10px;color:var(--sub);font-weight:600;margin-bottom:6px">自动校验</div>
            <div style="display:flex;flex-wrap:wrap;gap:10px 16px">${t.checks.map(c=>`<span style="font-size:9.5px;color:var(--success);display:flex;align-items:center;gap:5px">${icon('check',11)}${c}</span>`).join('')}</div>
            <div style="font-size:9.5px;color:var(--muted);margin-top:7px">写回 metadata_column.comment（草稿态，待发布）</div>
          </div>
        </div></div>
      <div class="ai-right">
        <div class="card"><div class="card-head"><h3>知识库</h3></div><div class="card-body" style="padding-top:10px">${kb}</div></div>
        <div class="card mt"><div class="card-head"><h3>学习曲线</h3><span class="sub">近 12 周</span></div>
          <div class="card-body" style="padding-top:8px">${areaChart([35,42,40,48,52,56,61,66,70,78,84,89],'#16A34A',[],{compact:true})}
            <div style="display:flex;gap:16px;margin-top:10px;font-size:10.5px;color:var(--muted)"><span>本月采纳率 <b style="color:var(--success);font-size:16px">89.2%</b></span><span style="color:var(--success);align-self:flex-end">+6.4pp</span></div></div></div>
      </div>
    </div>`:''}
    ${state.ai.tab==='kb'?`<div class="grid g3">${[['领域词典','1,284 条','表名/字段名到中文、分类、等级的映射，来源人工修正','#2563EB'],['指标口径','96 条','费用、收入、工作量等指标的计算口径与约束','#7C3AED'],['标准术语','412 条','数据标准与标准代码值，用于注释与分级校验','#0D9488']].map(k=>`
      <div class="card card-pad"><div style="display:flex;align-items:center;gap:10px;margin-bottom:8px"><div class="kico" style="width:32px;height:32px;border-radius:9px;background:${k[3]}1A;color:${k[3]};display:grid;place-items:center">${icon('book',15)}</div><b>${k[0]}</b><span style="margin-left:auto;color:var(--muted);font-size:10px">${k[1]}</span></div>
      <div style="font-size:11px;color:var(--muted);line-height:1.7">${k[2]}</div>
      <button class="btn sm" style="margin-top:10px" data-act="toast" data-msg="打开${k[0]}（原型演示）">查看 ${icon('right',12)}</button></div>`).join('')}</div>`:''}
    ${state.ai.tab==='eval'?evalView:''}
    ${state.ai.tab==='feedback'?`<div class="card"><div class="card-head"><h3>反馈记录</h3><span class="sub">最近 4 条</span></div>
      <div class="card-body" style="padding-top:10px"><table class="tbl"><thead><tr><th>时间</th><th>任务</th><th>对象</th><th>动作</th><th>操作人</th><th>原因</th></tr></thead><tbody>${feedback}</tbody></table></div></div>`:''}
    <div style="position:fixed;right:20px;bottom:74px;left:calc(var(--sidebar-w) + 24px);pointer-events:none"></div>`;
}

function viewQuality(){
  const rows = QUALITY_RULES.map((r,i)=>`<tr><td><b>${r.name}</b></td><td class="mono">${r.table}</td><td>${tag(r.type,'violet')}</td>
    <td>${statusTag(r.status)}</td><td>${r.score?`<div style="display:flex;align-items:center;gap:8px"><div class="qbar" style="width:64px"><i style="width:${r.score}%;background:${r.score>=95?'#16A34A':r.score>=85?'#0D9488':'#DC2626'}"></i></div>${r.score}</div>`:'—'}</td>
    <td style="color:var(--muted);font-size:11px">${r.last}</td>
    <td style="text-align:right"><button class="btn sm" data-act="run-rule" data-i="${i}">运行</button></td></tr>`).join('');
  return `${pageHead('数据质量','规则、检测与趋势',`
      <button class="btn" data-act="toast" data-msg="新建规则（原型演示）">${icon('plus',14)}新建规则</button>
      <button class="btn primary" data-act="run-all">${icon('play',14)}运行全部</button>`)}
    <div class="grid g4">${[['规则总数','42','+3 本周','#2563EB','#EFF6FF'],['通过率','96.4%','+1.8pp','#16A34A','#F0FDF4'],['异常规则','5','需处理','#DC2626','#FEF2F2'],['最近检测','08:00','全部完成','#0D9488','#F0FDFA']].map(k=>`
      <div class="card kpi"><div class="top"><div class="kico" style="background:${k[4]};color:${k[3]}">${icon('check',16)}</div><div class="label">${k[0]}</div></div>
      <div class="val">${k[1]}<span class="delta" style="color:${k[3]}">${k[2]}</span></div></div>`).join('')}</div>
    <div class="grid row2 mt">
      <div class="card"><div class="card-head"><h3>质量得分趋势</h3><span class="sub">近 7 天</span></div>
        <div class="card-body">${areaChart([92,93,91,95,94,96,96],'#0D9488',['10-27','10-28','10-29','10-30','10-31','11-01','11-02'])}</div></div>
      <div class="card"><div class="card-head"><h3>异常分布</h3><span class="sub">按规则类型</span></div>
        <div class="card-body">${[['唯一性',3,'#DC2626'],['完整性',1,'#D97706'],['有效性',1,'#7C3AED'],['一致性',0,'#0D9488'],['及时性',0,'#2563EB']].map(b=>`
          <div class="bar-row"><div class="name">${b[0]}</div><div class="track"><i style="width:${b[1]/3*100}%;background:${b[2]}"></i></div><div class="num">${b[1]}</div></div>`).join('')}</div></div>
    </div>
    <div class="card mt"><div class="card-head"><h3>质量规则</h3><span class="sub">${QUALITY_RULES.length} 条</span><div class="right"><div class="seg"><button class="on">全部</button><button data-act="toast" data-msg="按状态筛选（原型演示）">异常</button></div></div></div>
      <div class="card-body" style="padding-top:10px"><table class="tbl"><thead><tr><th>规则名称</th><th>作用表</th><th>类型</th><th>状态</th><th>得分</th><th>最近检测</th><th></th></tr></thead><tbody>${rows}</tbody></table></div></div>`;
}

function viewSettings(){
  const tabs = [['navigation','导航菜单',12],['system','系统参数',8],['dict','数据字典',5],['source','数据源类型',7]];
  const cur = tabs.find(x=>x[0]===state.sys.tab) || tabs[2];
  const q = state.sys.q.trim().toLowerCase();
  const types = DICT_TYPES.filter(x=>!q || x.name.toLowerCase().includes(q) || x.code.toLowerCase().includes(q));
  const dictType = DICT_TYPES.find(x=>x.code===state.sys.dictType) || DICT_TYPES[0];
  const rows = DICT_DATA[dictType.code] || [];
  const right = state.sys.tab !== 'dict'
    ? `<div class="empty">${icon(cur[0]==='navigation'?'menu':'gear',30)}<div style="margin-top:8px">「${cur[1]}」在原型中未展开</div><div style="font-size:10.5px">左侧切换到「数据字典」查看新的主从布局</div></div>`
    : `<div class="dict-split">
        <div class="dict-types">
          <div class="toolbar"><b>字典类型</b><span class="sub">共 ${DICT_TYPES.length} 个</span><div style="flex:1"></div>
            <div class="search" style="width:118px;height:26px;margin:0">${icon('search',12)}<input id="dictSearch" placeholder="搜索" style="font-size:10px" value="${state.sys.q}"/></div>
          </div>
          <div class="dict-type-list">${types.map(x=>`<div class="dict-type-item ${x.code===dictType.code?'on':''}" data-act="dict-type" data-v="${x.code}">
            <div class="dict-type-main"><b>${x.name}</b><span>${x.code}</span></div><span class="pill">${x.count}</span></div>`).join('')}</div>
        </div>
        <div class="dict-data">
          <div class="toolbar"><b>${dictType.name}</b><span class="sub">${dictType.code} · ${dictType.remark}</span><div style="flex:1"></div>
            <button class="btn sm primary" data-act="toast" data-msg="新增字典数据（原型演示）">${icon('plus',12)}新增</button></div>
          <table class="tbl"><thead><tr><th>标签</th><th>值</th><th>排序</th><th>默认</th><th>状态</th><th></th></tr></thead>
            <tbody>${rows.map(r=>`<tr><td><b>${r.label}</b></td><td class="mono">${r.value}</td><td>${r.sort}</td><td>${r.def?'是':'—'}</td>
              <td>${r.status===1?tag('启用','green'):tag('停用','gray')}</td>
              <td style="text-align:right"><button class="btn sm" data-act="toast" data-msg="编辑字典数据（原型演示）">编辑</button></td></tr>`).join('')}</tbody></table>
          <div style="display:flex;justify-content:space-between;padding-top:10px;color:var(--muted);font-size:10px">
            <span>第 1 / 1 页 · ${rows.length} 条</span><span>新增 / 编辑 / 停用均在右侧完成，不再弹抽屉</span></div>
        </div>
      </div>`;
  return `${pageHead('系统设置','配置项与数据字典',`<button class="btn" data-act="toast" data-msg="保存配置（原型演示）">${icon('check',14)}保存</button>`)}
    <div class="settings-grid">
      <div class="card"><div class="card-head"><h3>配置类型</h3></div>
        <div class="card-body" style="padding-top:8px">${tabs.map(x=>`
          <div class="cfg-item ${state.sys.tab===x[0]?'on':''}" data-act="cfg-type" data-v="${x[0]}">
            ${icon(x[0]==='dict'?'book':x[0]==='navigation'?'menu':x[0]==='source'?'db':'gear',15)}<span>${x[1]}</span><span class="cnt">${x[2]}</span></div>`).join('')}
        </div></div>
      <div class="card"><div class="card-head"><h3>${cur[1]}</h3><span class="sub">${state.sys.tab==='dict'?'左侧类型 · 右侧字典数据':'配置项维护'}</span></div>
        <div class="card-body">${right}</div></div>
    </div>`;
}

function viewDesign(){
  const colors = [['主色','#2563EB'],['辅助色','#0D9488'],['成功','#16A34A'],['警告','#D97706'],['危险','#DC2626'],['AI 紫','#7C3AED'],['背景','#F5F7FB'],['边框','#E6EAF2'],['主文字','#0F172A'],['次文字','#475569'],['辅助文字','#94A3B8'],['侧栏','#0B1220']];
  return `${pageHead('设计规范','颜色、字体、组件与交互状态',`<button class="btn" data-act="toggle-light">${icon(state.sidebarLight?'moon':'sun',14)}切换侧栏风格</button>
      <button class="btn" data-act="toggle-compact">${icon('layout',14)}${state.compact?'舒适':'紧凑'}密度</button>`)}
    <div class="grid row2">
      <div class="card"><div class="card-head"><h3>色彩</h3><span class="sub">一个主色 + 一个辅色，其余只表达语义</span></div>
        <div class="card-body"><div class="swatches">${colors.map(c=>`<div class="swatch"><div class="c" style="background:${c[1]}"></div><div class="l"><b>${c[0]}</b>${c[1]}</div></div>`).join('')}</div></div></div>
      <div class="card"><div class="card-head"><h3>字体层级</h3><span class="sub">PingFang SC · 数字等宽</span></div>
        <div class="card-body">
          ${[['Display','26 / 700','总览'],['H2','16 / 600','资产增长与质量趋势'],['Body','13 / 400','数据资产与治理全景'],['Caption','11 / 400','按日统计 · 全部主题域'],['Mono','11 / 400','dwd_visit_fee_detail']].map(t=>`
            <div class="type-row"><span class="s">${t[0]} · ${t[1]}</span><span style="font-size:${t[0]==='Display'?26:t[0]==='H2'?16:t[0]==='Body'?13:11}px;font-weight:${t[0]==='Display'?700:t[0]==='H2'?600:400};font-family:${t[0]==='Mono'?'var(--mono)':'var(--font)'}">${t[2]}</span></div>`).join('')}
        </div></div>
    </div>
    <div class="grid row2 mt">
      <div class="card"><div class="card-head"><h3>组件</h3><span class="sub">按钮 / 标签 / 输入 / 分段</span></div>
        <div class="card-body">
          <div class="comp-row"><button class="btn primary">主要按钮</button><button class="btn">次要按钮</button><button class="btn ghost">幽灵按钮</button><button class="btn danger">危险按钮</button><button class="btn" disabled>禁用</button></div>
          <div class="comp-row">${tag('已发布','green')}${tag('待复核','amber')}${tag('失败','red')}${tag('ADS','violet')}${tag('ODS','teal')}${tag('草稿','gray')}</div>
          <div class="comp-row"><div class="search" style="margin:0;width:220px">${icon('search',14)}<input placeholder="输入关键字"/></div>
            <div class="seg"><button class="on">近 7 天</button><button>近 30 天</button></div></div>
          <div class="comp-row"><div class="qbar" style="width:160px"><i style="width:78%;background:var(--primary)"></i></div><span style="font-size:11px;color:var(--muted)">进度 78%</span></div>
        </div></div>
      <div class="card"><div class="card-head"><h3>交互状态</h3><span class="sub">可点击元素必须有 hover / active / disabled</span></div>
        <div class="card-body">
          <div class="comp-row"><span style="font-size:11.5px;color:var(--sub)">侧栏项</span><a class="nav-item" style="width:150px;background:#16233C" href="#/design">${icon('grid',16)}<span>默认</span></a><a class="nav-item is-active" style="width:150px" href="#/design">${icon('grid',16)}<span>激活</span></a></div>
          <div class="comp-row"><span style="font-size:11.5px;color:var(--sub)">卡片</span><div class="card" style="padding:12px;width:180px">默认卡片</div><div class="card" style="padding:12px;width:180px;border-color:var(--primary);box-shadow:0 8px 20px rgba(37,99,235,.12)">选中卡片</div></div>
          <div class="comp-row"><button class="switch on" data-act="toggle-light"></button><span style="font-size:11px;color:var(--muted)">开关 · 开</span><button class="switch" data-act="toggle-light"></button><span style="font-size:11px;color:var(--muted)">开关 · 关</span></div>
        </div></div>
    </div>`;
}

function viewPlaceholder(){
  return `${pageHead(TITLES[state.route],'该模块将在后续迭代中展开',`<button class="btn" data-act="toast" data-msg="返回总览（原型演示）">返回总览</button>`)}
    <div class="card"><div class="placeholder">${icon('layers',40)}
      <h2>${TITLES[state.route]} · 建设中</h2>
      <p>原型先覆盖「总览 / 资产目录 / 元数据 / 血缘 / 质量 / AI 工作台」，其余页面沿用同一套壳与组件。</p>
      <div style="margin-top:14px"><button class="btn primary" data-act="go-dashboard">回到总览</button></div></div></div>`;
}

function extraCell(v){
  if(v && typeof v==='object') return tag(v.text, v.color||'gray');
  return v == null ? '—' : v;
}
function viewExtra(){
  const p = EXTRA_PAGES[state.route];
  if(!p) return viewPlaceholder();
  const kpis = `<div class="grid g4 mt">${p.kpis.map(k=>`
    <div class="card kpi"><div class="top"><div class="kico" style="background:${k.bg};color:${k.color}">${icon(k.ic||'grid',16)}</div><div class="label">${k.label}</div></div>
    <div class="val">${k.val}<span class="delta" style="color:${k.color}">${k.delta}</span><span class="note">${k.note}</span></div>
    ${sparkline(k.spark,k.color)}</div>`).join('')}</div>`;
  let body='';
  if(p.kind==='cards'){
    body = `<div class="card"><div class="card-head"><h3>${p.title} · 核心指标</h3><span class="sub">${p.service}</span></div>
      <div class="card-body"><div class="grid g2">${p.cards.map(c=>`<div class="type-row"><div><b>${c.title}</b><div style="font-size:10.5px;color:var(--muted);margin-top:3px">${c.sub}</div></div><b style="font-size:20px;color:${c.color}">${c.value}</b></div>`).join('')}</div></div></div>`;
  } else if(p.kind==='map'){
    body = `<div class="card"><div class="card-head"><h3>${p.title} · 资产关系图</h3><span class="sub">按 ODS → DWD → DWS → ADS 分层</span></div>
      <div class="card-body"><div class="map-grid">${['ODS','DWD','DWS','ADS'].map((layer,i)=>`<div class="map-lane"><b>${layer}</b>${(i===0?['ods_his_oe_orderdetail','ods_his_pa_adm']:i===1?['dwd_visit_fee_detail','dwd_visit_order']:i===2?['dws_outpatient_visit_agg']:['ads_outpatient_workload']).map(n=>`<div class="map-node">${n}</div>`).join('')}</div>`).join('')}</div></div></div>`;
  } else {
    const rows = p.table.rows.map(r=>`<tr>${r.map(c=>`<td>${extraCell(c)}</td>`).join('')}</tr>`).join('');
    body = `<div class="card"><div class="card-head"><h3>${p.title} · 数据列表</h3><span class="sub">演示数据 · 可点击原型</span></div>
      <div class="card-body"><div class="tabs">${p.tabs.map((x,i)=>`<button class="${i===0?'on':''}">${x}</button>`).join('')}</div>
      <table class="tbl"><thead><tr>${p.table.head.map(h=>`<th>${h}</th>`).join('')}</tr></thead><tbody>${rows}</tbody></table></div></div>`;
  }
  const side = `<div class="card"><div class="card-head"><h3>模块能力</h3><span class="sub">${p.badge}</span></div>
    <div class="card-body"><div class="module-service">${icon('target',14)} ${p.service}</div>
    ${p.cap.map(c=>`<div class="cap-item">${icon('check',12)}<span>${c}</span></div>`).join('')}
    <div class="side-tip">${icon('spark',12)} 原型覆盖此模块的主流程与关键状态。</div></div></div>`;
  return `${pageHead(p.title,p.sub,`<button class="btn" data-act="toast" data-msg="导出（原型演示）">${icon('download',14)}导出</button><button class="btn primary" data-act="toast" data-msg="新建（原型演示）">${icon('plus',14)}新建</button>`)}
    ${p.insight?`<div class="insight"><div class="txt"><b>AI 洞察</b>${p.insight}</div><div class="link" data-act="go-ai">查看建议 ${icon('right',12)}</div></div>`:''}
    ${kpis}
    <div class="grid row2 mt">${body}${side}</div>`;
}

/* ------------------------------ render ------------------------------ */
function content(){
  switch(state.route){
    case 'dashboard': return viewDashboard();
    case 'catalog': return viewCatalog();
    case 'metadata': return viewMetadata();
    case 'lineage': return viewLineage();
    case 'quality': return viewQuality();
    case 'settings': return viewSettings();
    case 'ai': return viewAI();
    case 'design': return viewDesign();
    default: return EXTRA_PAGES[state.route] ? viewExtra() : viewPlaceholder();
  }
}
function layers(){
  const a = state.catalog.selected ? ASSETS.find(x=>x.id===state.catalog.selected) : null;
  return `${a?`<div class="overlay on" data-act="close-drawer"></div>
    <aside class="drawer on"><div class="dhead"><h3>${a.name}</h3><span class="right" style="margin-left:auto">${statusTag(a.status)}</span>
      <button class="icon-btn" data-act="close-drawer">${icon('close',16)}</button></div>
      <div class="dbody">
        <div style="font-size:11px;color:var(--muted);margin-bottom:4px">资产编码</div><div class="mono" style="margin-bottom:14px">${a.code}</div>
        <div class="grid g2" style="gap:10px">
          ${[['主题域',a.domain],['分层',a.layer],['负责人',a.owner],['质量分',a.quality]].map(x=>`<div style="background:var(--surface-2);border-radius:8px;padding:10px"><div style="font-size:10px;color:var(--muted)">${x[0]}</div><b>${x[1]}</b></div>`).join('')}
        </div>
        <div style="margin-top:16px;font-size:11px;color:var(--sub);font-weight:600">血缘摘要</div>
        <div style="font-size:11.5px;color:var(--muted);line-height:1.9;margin-top:6px">上游 2 张表 · 下游 3 张报表 · 字段级覆盖 78%</div>
      </div>
      <div class="dfoot"><button class="btn" data-act="close-drawer">关闭</button>
        <button class="btn primary" data-act="asset-lineage" data-id="${a.id}">查看血缘</button></div></aside>`:''}
    ${state.help?`<div class="overlay on" data-act="close-help"></div>
      <div class="modal on"><div class="mhead"><h3>原型使用说明</h3><button class="icon-btn" style="margin-left:auto" data-act="close-help">${icon('close',16)}</button></div>
        <div class="mbody">
          <p><b>可点击的地方：</b></p>
          <p>· 左侧导航切换全部产品模块页面（共 72 个页面，含 AI、二级页面与驾驶舱）<br/>
             · 总览：切换时间范围、点 AI 洞察进入工作台<br/>
             · 资产目录：搜索、按主题域筛选、点行打开详情 → 查看血缘<br/>
             · 元数据：切换数据源/schema、点「AI 生成注释」进入 AI 任务<br/>
             · 血缘：顶部按中文名搜索（如「医嘱号」），点结果直接定位图谱；点节点看转换逻辑/影响分析/字段链路<br/>
             · 系统设置：左侧配置类型，数据字典为「左类型 / 右数据」的主从布局<br/>
             · AI：切换任务、切换 Tab、采纳/修改/跳过，观察状态与提示<br/>
             · 右下角「原型设置」可切换侧栏深浅、密度</p>
          <p style="color:var(--muted)">数据均为演示数据，操作不会写库；刷新后恢复初始状态（外观设置会保留）。</p>
        </div>
        <div class="mfoot"><button class="btn primary" data-act="close-help">知道了</button></div></div>`:''}`;
}
function render(){
  document.body.className = [state.collapsed?'collapsed':'', state.sidebarLight?'sidebar-light':'', state.compact?'compact':''].filter(Boolean).join(' ');
  $('#app').innerHTML = `<div class="app">${sidebar()}<div class="main">${header()}<div class="content">${content()}</div></div></div>
    <div class="fab">
      <button data-act="help">${icon('info',14)}原型说明</button>
      <button data-act="settings">${icon('gear',14)}原型设置</button>
    </div>
    <div class="settings ${state.settings?'on':''}" id="settings">
      <h4>原型设置</h4>
      <div class="row"><span>深色侧栏</span><button class="switch ${state.sidebarLight?'':'on'}" data-act="toggle-light"></button></div>
      <div class="row"><span>紧凑密度</span><button class="switch ${state.compact?'on':''}" data-act="toggle-compact"></button></div>
      <div class="row"><span>收起侧栏</span><button class="switch ${state.collapsed?'on':''}" data-act="toggle-collapse"></button></div>
      <div style="border-top:1px solid var(--line);margin-top:8px;padding-top:8px;font-size:10px;color:var(--muted)">设置仅保存在本机浏览器</div>
    </div>`;
  $('#layers').innerHTML = layers();
  requestAnimationFrame(drawEdges);
}

/* edges */
function drawEdges(){
  const wrap = $('#canvasWrap'), svg = $('#edges');
  if(!wrap || !svg) return;
  const wr = wrap.getBoundingClientRect();
  if(!wr.width) return;
  svg.setAttribute('viewBox', `0 0 ${wr.width} ${wr.height}`);
  svg.setAttribute('width', wr.width); svg.setAttribute('height', wr.height);
  const sel = state.lineage.selected;
  const paths = LINEAGE.edges.map(([a,b,main])=>{
    const ea = document.querySelector(`[data-act="node"][data-id="${a}"]`);
    const eb = document.querySelector(`[data-act="node"][data-id="${b}"]`);
    if(!ea || !eb) return '';
    const ra = ea.getBoundingClientRect(), rb = eb.getBoundingClientRect();
    const x1 = ra.right - wr.left, y1 = ra.top + ra.height/2 - wr.top;
    const x2 = rb.left - wr.left, y2 = rb.top + rb.height/2 - wr.top;
    const mx = (x1+x2)/2;
    const active = sel===a || sel===b || (a==='dws:0' && b==='dwd:0');
    return `<path class="edge ${active?'on':''} ${main?'':'dash'}" d="M${x1} ${y1} C${mx} ${y1} ${mx} ${y2} ${x2} ${y2}"/>`;
  }).join('');
  svg.innerHTML = paths;
}

/* ------------------------------ events ------------------------------ */
document.addEventListener('click', (e)=>{
  const el = e.target.closest('[data-act]');
  if(!el){
    if(state.settings){ state.settings=false; const s=$('#settings'); if(s) s.classList.remove('on'); }
    return;
  }
  const act = el.dataset.act;
  const v = el.dataset.v;
  switch(act){
    case 'toast': toast(el.dataset.msg || '原型演示'); break;
    case 'go-ai': state.route='ai'; state.ai.tab='queue'; go('ai'); break;
    case 'go-dashboard': go('dashboard'); break;
    case 'range': state.range = v; render(); break;
    case 'toggle-collapse': state.collapsed = !state.collapsed; persist(); render(); break;
    case 'toggle-light': state.sidebarLight = !state.sidebarLight; persist(); render(); break;
    case 'toggle-compact': state.compact = !state.compact; persist(); render(); break;
    case 'settings': state.settings = !state.settings; { const s=$('#settings'); if(s) s.classList.toggle('on', state.settings); } break;
    case 'help': state.help = true; render(); break;
    case 'close-help': state.help = false; render(); break;
    case 'notify': toast('3 条待处理通知：2 个质量异常、1 个血缘待确认'); break;
    case 'focus-search': { const i=$('#globalSearch'); if(i) i.focus(); break; }
    /* catalog */
    case 'asset': state.catalog.selected = el.dataset.id; render(); break;
    case 'close-drawer': state.catalog.selected = null; render(); break;
    case 'asset-lineage': state.catalog.selected=null; state.lineage.selected='report:0'; go('lineage'); break;
    case 'cat': state.catalog.cat = v; render(); break;
    /* metadata */
    case 'meta-type': state.meta.type = v; render(); break;
    case 'meta-ds': state.meta.ds = v; state.meta.schema = META[v].schemas[0].key; render(); break;
    case 'meta-schema': state.meta.schema = v; render(); break;
    case 'meta-table': toast('打开表：' + el.dataset.name + '（原型演示）'); break;
    case 'ai-annotate': state.ai.task='t2'; state.ai.tab='queue'; go('ai'); break;
    /* lineage */
    case 'node': state.lineage.selected = el.dataset.id; render(); break;
    case 'lineage-search': { const i = $('#lineageSearch'); state.lineage.q = i ? i.value.trim() : ''; render(); break; }
    case 'lineage-result': state.lineage.selected = el.dataset.node; state.lineage.q = ''; render(); break;
    case 'cfg-type': state.sys.tab = v; render(); break;
    case 'dict-type': state.sys.dictType = v; render(); break;
    case 'dir': state.lineage.direction = v; render(); break;
    case 'toggle-field': state.lineage.field = !state.lineage.field; render(); break;
    /* ai */
    case 'ai-task': state.ai.task = el.dataset.id; render(); break;
    case 'ai-tab': state.ai.tab = v; render(); break;
    case 'ai-accept':
    case 'ai-modify': {
      const t = AI_TASKS.find(x=>x.id===el.dataset.id);
      if(t){ t.status='已采纳'; t.pct=100; toast(act==='ai-modify'?'已保存人工修正并纳入样本库':'已采纳，写入草稿待发布'); render(); }
      break;
    }
    case 'ai-skip': {
      const i = AI_TASKS.findIndex(x=>x.id===el.dataset.id);
      const next = AI_TASKS[i+1] || AI_TASKS[0];
      state.ai.task = next.id; toast('已跳过，切换到下一个任务'); render(); break;
    }
    /* quality */
    case 'run-rule': {
      const i = +el.dataset.i; const r = QUALITY_RULES[i];
      r.status='通过'; r.score=99.1; r.last='刚刚';
      toast(`规则「${r.name}」执行完成：通过`); render(); break;
    }
    case 'run-all': QUALITY_RULES.forEach(r=>{ if(r.status!=='通过'){ r.status='通过'; r.score=98.6; r.last='刚刚'; } }); toast('全部规则执行完成，5 条通过'); render(); break;
  }
});
document.addEventListener('keydown', (e)=>{
  if((e.ctrlKey||e.metaKey) && e.key.toLowerCase()==='k'){ e.preventDefault(); const i=$('#globalSearch'); if(i) i.focus(); }
  if(e.key==='Enter' && e.target && (e.target.id==='globalSearch' || e.target.id==='catalogSearch')){
    state.catalog.q = e.target.value; state.route='catalog'; go('catalog');
  }
  if(e.key==='Enter' && e.target && e.target.id==='lineageSearch'){
    state.lineage.q = e.target.value.trim(); render();
  }
  if(e.key==='Enter' && e.target && e.target.id==='dictSearch'){
    state.sys.q = e.target.value.trim(); render();
  }
});
window.addEventListener('resize', ()=>{ clearTimeout(window.__rz); window.__rz=setTimeout(drawEdges,120); });
window.addEventListener('hashchange', ()=>{
  const r = (location.hash||'#/dashboard').replace('#/','') || 'dashboard';
  state.route = TITLES[r] ? r : 'dashboard';
  state.help = false;
  state.settings = false;
  state.catalog.selected = null;
  render();
});

/* merge full-module extra pages */
Object.assign(EXTRA_PAGES, window.EXTRA_PAGES_EXTRA || {});
Object.assign(TITLES, window.TITLE_EXTRA || {});
Object.assign(CRUMB, window.CRUMB_EXTRA || {});
if(window.NAV_MERGE){
  Object.entries(window.NAV_MERGE).forEach(([group, items])=>{
    const g = NAV.find(x=>x.group===group);
    if(g) g.items.push(...items); else NAV.push({group,items});
  });
}

/* boot */
(function(){
  const r = (location.hash||'#/dashboard').replace('#/','') || 'dashboard';
  state.route = TITLES[r] ? r : 'dashboard';
  render();
})();
