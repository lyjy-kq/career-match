import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/HomeView.vue'
import login from "@/views/login.vue"
import china from "@/views/ChinaView.vue"
import province from "@/views/ProvinceView.vue"
import salaryEXP from "@/views/SalaryLevel.vue"
import salaryQua from "@/views/salary.vue"
import match from "@/views/match.vue"
import education from "@/views/education.vue"
import DetailEdu from "@/components/DetailEdu.vue"
import DetailExp from "@/components/DetailExp.vue"
import DetailCompany from "@/components/DetailCompany.vue"
import profession from "@/views/profession.vue";
import userProfile from "@/views/UserProfile.vue";
import resumeView from "@/views/ResumeView.vue";
import editResume from "@/views/EditResumeView.vue";
import adminPanel from "@/views/AdminPanel.vue";
import adminProfile from "@/views/AdminProfile.vue";
import employmentView from "@/views/EmploymentView.vue";
import jobDataView from "@/views/JobDataView.vue";

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'login',
      component: login
    },
    {
      path: '/Home',
      name: 'Home',
      component: Home
    },
    {
      path: '/admin',
      name: 'admin',
      component: adminPanel,
      meta: { requiresAdmin: true }
    },
    {
      path: '/admin/profile',
      name: 'adminProfile',
      component: adminProfile,
      meta: { requiresAdmin: true }
    },
    {
      path: '/about',
      name: 'about',
      component: () => import('../views/AboutView.vue')
    },
    {
      path: '/employment',
      name: 'employment',
      component: employmentView
    },
    {
      path: '/job-data',
      name: 'jobData',
      component: jobDataView
    },
    {
      path: '/skill',
      name: 'skill',
      component: () => import('../views/skill.vue')
    },
    {
      path: '/ability',
      name: 'ability',
      component: () => import('../views/ability.vue')
    },
    {
      path: '/DetailSkill',
      name: 'DetailSkill',
      component: () => import('@/components/DetailSkill.vue'),
      props: (route) => ({ field: route.query.field }) // 传递参数为 props
    },
    {
      path: '/company',
      name: 'company',
      component: () => import('../views/company.vue')
    },
    {
      path: '/china',
      name: 'china',
      component: china
    },
    {
      path: '/china/:provinceName',
      name: `province`,
      component: province,
      props: true,
    },
    {
      path: '/salary/qualification',
      name: 'salaryQua',
      component: salaryQua
    },
    {
      path: '/salary/experience',
      name: 'salaryEXP',
      component: salaryEXP
    },
    {
      path: '/match',
      name: 'match',
      component: match
    },
    {
      path: '/education',
      name: 'education',
      component: education
    },
    {
      path: '/DetailEdu',
      name: 'DetailEdu',
      component: DetailEdu
    },
    {
      path: '/DetailExp',
      name: 'DetailExp',
      component: DetailExp
    },
    {
      path: '/DetailCompany',
      name: 'DetailCompany',
      component: DetailCompany
    },
    {
      path: '/profession',
      name: 'profession',
      component: profession
    },
    {
      path: '/profile',
      name: 'userProfile',
      component: userProfile
    },
    {
      path: '/resume',
      name: 'resume',
      component: resumeView
    },
    {
      path: '/resume/edit',
      name: 'editResume',
      component: editResume
    },
    {
      path: '/legal/user-manual',
      name: 'user-manual',
      component: () => import('../views/Legal/UserManual.vue')
    },
    {
      path: '/legal/terms-of-service',
      name: 'terms-of-service',
      component: () => import('../views/Legal/TermsOfService.vue')
    },
    {
      path: '/legal/privacy-policy',
      name: 'privacy-policy',
      component: () => import('../views/Legal/PrivacyPolicy.vue')
    },
    {
      path: '/analysis-report',
      name: 'AnalysisReport',
      component: () => import('@/views/AnalysisReportView.vue')
    },
  ]
})

export default router