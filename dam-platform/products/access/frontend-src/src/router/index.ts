import { createRouter, createWebHistory } from 'vue-router'
import { getModuleNavigation } from '@/config/navigation'
import { SYSTEM_CONFIG_ROLES, rolesForModule } from '@/config/roles'
import { useUserStore } from '@/store/user'
import { isProductMode, productAllowsPath, productHomePath, productTitle } from '@/config/product'

declare module 'vue-router' {
  interface RouteMeta {
    title?: string
    icon?: string
    hidden?: boolean
    /** 允许访问的角色编码；未声明时所有登录用户可访问，super_admin 始终放行 */
    roles?: string[]
    /** 模块编码：MainLayout 据此切换为模块详细菜单，刷新后依然有效 */
    moduleCode?: string
    /** 模块名称，便于调试与面包屑兜底 */
    moduleName?: string
    /** 模块详细菜单编码（对应 config/navigation.ts 中的映射） */
    moduleMenu?: string
  }
}

/** 为模块路由生成统一 meta，避免模块编码、名称与导航配置不一致 */
function moduleMeta(code: string, title: string, icon?: string, roles: string[] = rolesForModule(code)) {
  const navigation = getModuleNavigation(code)
  return {
    title,
    ...(icon ? { icon } : {}),
    moduleCode: code,
    moduleName: navigation?.name || code,
    moduleMenu: code,
    roles
  }
}

/** 驾驶舱标题与图标统一在这里声明，routes 与页面保持同一份文案 */
const cockpitMeta = (title: string, icon: string, roles: string[]) => ({ title, icon, roles })

const routes = [
  { path: '/login', component: () => import('@/views/auth/Login.vue'), meta: { title: '登录' } },
  {
    path: '/',
    component: () => import('@/components/layout/MainLayout.vue'),
    // 默认首页由角色决定；守卫会在 /auth/me 返回后再次校准
    redirect: () => isProductMode() ? productHomePath() : useUserStore().homePath,
    children: [
      // 角色驾驶舱
      {
        path: 'cockpit/super',
        component: () => import('@/views/cockpit/SuperCockpit.vue'),
        meta: cockpitMeta('超级管理驾驶舱', 'Setting', ['super_admin'])
      },
      {
        path: 'cockpit/executive',
        component: () => import('@/views/cockpit/ExecutiveCockpit.vue'),
        meta: cockpitMeta('院领导驾驶舱', 'TrendCharts', ['executive'])
      },
      {
        path: 'cockpit/department',
        component: () => import('@/views/cockpit/DepartmentCockpit.vue'),
        meta: cockpitMeta('科室驾驶舱', 'DataBoard', ['department_head'])
      },
      {
        path: 'cockpit/ops',
        component: () => import('@/views/cockpit/OpsCockpit.vue'),
        meta: cockpitMeta('平台驾驶舱', 'Monitor', ['data_ops'])
      },
      {
        path: 'cockpit/developer',
        component: () => import('@/views/cockpit/DeveloperCockpit.vue'),
        meta: cockpitMeta('开发工作台', 'Cpu', ['developer'])
      },
      {
        path: 'cockpit/governance',
        component: () => import('@/views/cockpit/PlaceholderCockpit.vue'),
        props: { variant: 'governance' },
        meta: cockpitMeta('数据管家驾驶舱', 'Histogram', ['governor'])
      },
      {
        path: 'cockpit/business',
        component: () => import('@/views/cockpit/PlaceholderCockpit.vue'),
        props: { variant: 'business' },
        meta: cockpitMeta('业务驾驶舱', 'User', ['business'])
      },
      {
        path: 'cockpit/security',
        component: () => import('@/views/cockpit/PlaceholderCockpit.vue'),
        props: { variant: 'security' },
        meta: cockpitMeta('安全驾驶舱', 'Lock', ['security'])
      },
      // 兼容入口：旧首页 /dashboard 按角色重定向到默认驾驶舱（路由守卫中兜底）
      { path: 'dashboard', redirect: () => useUserStore().homePath, meta: { title: '首页' } },
      // 产品中心（原统一门户）：能力域总览与模块入口，单窗口内跳转
      { path: 'portal', component: () => import('@/views/portal/PortalHome.vue'), meta: { title: '产品中心', icon: 'Grid' } },
      { path: 'app-home', component: () => import('@/views/app/AppHome.vue'), meta: { title: '数据应用', icon: 'Grid' } },
      { path: 'app-market', component: () => import('@/views/app/AppMarket.vue'), meta: { title: '数据市场', icon: 'Shop' } },
      { path: 'app-studio', component: () => import('@/views/app/AppStudio.vue'), meta: { title: '应用开发', icon: 'Monitor' } },
      { path: 'domains/:domainCode', component: () => import('@/views/portal/DomainHome.vue'), meta: { title: '能力域', icon: 'Grid', hidden: true } },
      // 数据资产模块：资产目录 / 元数据管理 / 资产详情
      { path: 'catalog', component: () => import('@/views/catalog/AssetList.vue'), meta: moduleMeta('DAM', '资产目录', 'FolderOpened') },
      { path: 'catalog/contracts', component: () => import('@/views/catalog/DataContracts.vue'), meta: { title: '数据契约', icon: 'DocumentChecked' } },
      { path: 'catalog/data-map', component: () => import('@/views/catalog/DataMap.vue'), meta: { title: '数据地图', icon: 'Share' } },
      { path: 'catalog-detail/:id', component: () => import('@/views/catalog/AssetDetail.vue'), meta: moduleMeta('DAM', '资产详情', 'Document') },
      { path: 'metadata', component: () => import('@/views/catalog/MetadataCollection.vue'), meta: moduleMeta('DAM', '元数据管理', 'DataBoard') },
      { path: 'storage', component: () => import('@/views/storage/StorageHome.vue'), meta: { title: '存储与计算', icon: 'Coin' } },
      { path: 'mdm', component: () => import('@/views/mdm/MdmHome.vue'), meta: { title: '主数据管理', icon: 'Connection' } },
      { path: 'data-sources', component: () => import('@/views/catalog/DataSourceList.vue'), meta: moduleMeta('INT', '数据源管理', 'Connection') },
      // 标准与模型
      { path: 'models', component: () => import('@/views/catalog/ModelManagement.vue'), meta: moduleMeta('MDL', '模型管理', 'Collection') },
      { path: 'models/governance', component: () => import('@/views/model/ModelGovernance.vue'), meta: { title: '模型治理', icon: 'SetUp' } },
      { path: 'standard', component: () => import('@/views/standard/Index.vue'), meta: moduleMeta('STD', '数据标准', 'Document') },
      { path: 'standard/naming', component: () => import('@/views/standard/NamingRules.vue'), meta: { title: '命名规范', icon: 'EditPen' } },
      { path: 'standard/versions', component: () => import('@/views/standard/StandardVersions.vue'), meta: { title: '标准版本', icon: 'Files' } },
      { path: 'standard/categories', component: () => import('@/views/standard/StandardCategories.vue'), meta: { title: '标准分类', icon: 'Folder' } },
      // 数据工程
      { path: 'integration', component: () => import('@/views/integration/IntegrationManagement.vue'), meta: moduleMeta('INT', '数据集成', 'Connection') },
      { path: 'integration/checkpoints', component: () => import('@/views/integration/IntegrationCheckpoints.vue'), meta: { title: '位点与校验', icon: 'Checked' } },
      { path: 'integration/streams', component: () => import('@/views/integration/IntegrationStreams.vue'), meta: { title: 'CDC 与消息', icon: 'Connection' } },
      { path: 'develop', component: () => import('@/views/develop/DataDevelopment.vue'), meta: moduleMeta('DEV', '数据开发', 'Cpu') },
      { path: 'develop/sql-editor', component: () => import('@/views/develop/SqlEditor.vue'), meta: { title: 'SQL 编辑器', icon: 'Edit' } },
      { path: 'develop/governance', component: () => import('@/views/dev/DevGovernance.vue'), meta: { title: '开发治理', icon: 'SetUp' } },
      { path: 'scheduler', component: () => import('@/views/scheduler/SchedulerManagement.vue'), meta: moduleMeta('SCH', '调度中心', 'Timer') },
      { path: 'scheduler/operations', component: () => import('@/views/scheduler/SchedulerOperations.vue'), meta: { title: '调度运维', icon: 'Operation' } },
      { path: 'scheduler/resources', component: () => import('@/views/scheduler/SchedulerResources.vue'), meta: { title: '资源组', icon: 'Cpu' } },
      // 数据治理
      { path: 'lineage', component: () => import('@/views/lineage/Index.vue'), meta: moduleMeta('LIN', '数据血缘', 'Share') },
      { path: 'quality', component: () => import('@/views/quality/Index.vue'), meta: moduleMeta('DQ', '数据质量', 'Histogram') },
      { path: 'quality/closure', component: () => import('@/views/quality/Closure.vue'), meta: { title: '质量闭环', icon: 'CircleCheck' } },
      { path: 'security', component: () => import('@/views/security/Index.vue'), meta: moduleMeta('SEC', '安全管控', 'Lock') },
      { path: 'security/policies', component: () => import('@/views/security/DataPolicies.vue'), meta: { title: '行列权限', icon: 'Lock' } },
      { path: 'lifecycle', component: () => import('@/views/lifecycle/Index.vue'), meta: moduleMeta('LIF', '生命周期管理', 'Odometer') },
      // 指标与分析
      { path: 'metrics', component: () => import('@/views/metric/MetricManagement.vue'), meta: moduleMeta('MET', '指标管理', 'TrendCharts') },
      { path: 'metrics/governance', component: () => import('@/views/metric/MetricGovernance.vue'), meta: { title: '指标治理', icon: 'CircleCheck' } },
      { path: 'metrics/semantics', component: () => import('@/views/metric/MetricSemantics.vue'), meta: { title: '指标语义', icon: 'SetUp' } },
      { path: 'reports', component: () => import('@/views/report/ReportCenter.vue'), meta: moduleMeta('RPT', '报表体系', 'DataAnalysis') },
      { path: 'reports/subscriptions', component: () => import('@/views/report/ReportSubscriptions.vue'), meta: { title: '报表订阅', icon: 'Bell' } },
      { path: 'reports/self-service', component: () => import('@/views/report/ReportSelfService.vue'), meta: { title: '自助分析', icon: 'Search' } },
      { path: 'reports/designer', component: () => import('@/views/report/ReportDesigner.vue'), meta: { title: '报表设计', icon: 'Grid' } },
      { path: 'reports/dashboards', component: () => import('@/views/report/ReportDashboards.vue'), meta: { title: '报表看板', icon: 'DataBoard' } },
      // 数据服务
      { path: 'data-service', component: () => import('@/views/dataService/DataServiceManagement.vue'), meta: moduleMeta('DS', '数据服务', 'Link') },
      { path: 'data-service/governance', component: () => import('@/views/dataService/DataServiceGovernance.vue'), meta: { title: 'API 治理', icon: 'SetUp' } },
      // AI 与知识：知识中心独立路由，内部复用 AI 工作台同一套知识库组件
      { path: 'knowledge', component: () => import('@/views/knowledge/KnowledgePage.vue'), meta: moduleMeta('KNO', '知识中心', 'Reading') },
      { path: 'agent', component: () => import('@/views/agent/AgentWorkbench.vue'), meta: moduleMeta('AI', 'AI 工作台', 'MagicStick') },
      { path: 'agent/prompts', component: () => import('@/views/agent/PromptTemplates.vue'), meta: { title: 'Prompt 模板', icon: 'Document' } },
      // 兼容旧入口：AI 任务中心页面继续保留（不在初始菜单展示）
      { path: 'agent/tasks', component: () => import('@/views/agent/AiTaskCenter.vue'), meta: { ...moduleMeta('AI', 'AI 任务中心', 'Tickets'), hidden: true } },
      { path: 'agent/governance', component: () => import('@/views/agent/AiGovernance.vue'), meta: { title: 'AI 治理', icon: 'CircleCheck' } },
      // 平台与运维
      { path: 'task-center', component: () => import('@/views/taskCenter/TaskCenter.vue'), meta: moduleMeta('TC', '任务中心', 'Tickets') },
      { path: 'task-center/operations', component: () => import('@/views/taskCenter/TaskOperations.vue'), meta: { title: '任务运维', icon: 'Operation' } },
      { path: 'operations', component: () => import('@/views/operations/Index.vue'), meta: moduleMeta('OPS', '工单中心', 'Tickets') },
      { path: 'observability', component: () => import('@/views/observability/ObservabilityHome.vue'), meta: { title: '可观测', icon: 'DataLine' } },
      // 固定入口：个人中心 / 系统配置始终使用门户模式
      { path: 'profile', component: () => import('@/views/system/Profile.vue'), meta: { title: '个人中心', hidden: true } },
      // /system-config 是固定入口（门户模式）；系统管理 / 模型网关使用带模块编码的路径，
      // 刷新后仍由路由 meta 恢复模块详细菜单。
      {
        path: 'system-config',
        component: () => import('@/views/system/SystemConfig.vue'),
        meta: { title: '系统配置', icon: 'Setting', roles: SYSTEM_CONFIG_ROLES }
      },
      { path: 'system-config/governance', component: () => import('@/views/system/SystemGovernance.vue'), meta: { title: '系统治理', icon: 'SetUp' } },
      {
        path: 'system-config/SYS',
        component: () => import('@/views/system/SystemConfig.vue'),
        meta: moduleMeta('SYS', '系统配置', 'Setting', SYSTEM_CONFIG_ROLES)
      },
      {
        path: 'system-config/MGW',
        component: () => import('@/views/system/SystemConfig.vue'),
        meta: moduleMeta('MGW', '系统配置', 'Setting', SYSTEM_CONFIG_ROLES)
      }
    ]
  },
  // 未匹配的地址回到角色默认首页，避免空白页或死链；未登录时由守卫统一转到登录页
  { path: '/:pathMatch(.*)*', redirect: () => useUserStore().homePath }
]

// 产品级构建：只暴露本产品路由，避免产品包携带其他产品的页面入口
function filterProductRoutes(list: any[]): any[] {
  if (!isProductMode()) return list
  return list
    .filter((route: any) => route.path === '/login' || productAllowsPath(route.path || ''))
    .map((route: any) => route.children
      ? { ...route, children: route.children.filter((child: any) => productAllowsPath('/' + child.path)) }
      : route)
}

const productRoutes = filterProductRoutes(routes)

const router = createRouter({
  history: createWebHistory(),
  routes: productRoutes
})

router.beforeEach(async (to) => {
  const token = localStorage.getItem('token')
  // 登录页保持可用（已登录时也允许访问，便于切换账号）
  if (to.path === '/login') return true
  if (!token) {
    return {
      path: '/login',
      query: to.fullPath && to.fullPath !== '/' ? { redirect: to.fullPath } : undefined
    }
  }

  const userStore = useUserStore()
  // 每次进入应用首次导航时刷新 /auth/me，确保角色/defaultCockpit 与后端一致
  await userStore.ensureProfile()

  // 产品级前端不允许跳转到其他产品路径
  if (isProductMode() && !productAllowsPath(to.path)) {
    return productHomePath()
  }

  // 旧首页兼容：/ 与 /dashboard 按角色默认驾驶舱跳转
  if (to.path === '/' || to.path === '/dashboard') {
    return userStore.homePath
  }

  // meta.roles 路由级授权：未授权回到自己的默认驾驶舱，super_admin 始终放行
  if (!userStore.canAccess(to.meta.roles)) {
    const homePath = userStore.homePath
    if (to.path === homePath) return true
    return homePath
  }

  return true
})

export default router
