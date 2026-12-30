/**
 * Gorealla Application Modules Configuration
 *
 * This file contains the configuration for all application modules
 * that appear in the module switcher (9-dot menu).
 *
 * Module Structure:
 * - id: Unique identifier for the module
 * - name: Display name shown in the module switcher
 * - imageUrl: Path to the module icon image (PNG/SVG)
 * - cardImage: Path to the module card background image
 * - route: Vue Router route path for the module
 * - description: Optional tooltip description
 * - enabled: Optional flag to enable/disable module (default: true)
 */

// Import images
import gorillaFace from 'assets/gorilla-face.jpg'
import squirrelFace from 'assets/squirrel-face.jpg'
import eagleFace from 'assets/eagle-face.jpg'
import owlFace from 'assets/owl-face.jpg'
import foxFace from 'assets/fox-face.jpg'
import pigeonFace from 'assets/piegeon-face.jpg'

// Import card images
import gorillaCard from 'assets/gorilla-card.jpg'
import squirrelCard from 'assets/squirrel-card.jpg'
import eagleCard from 'assets/eagle-card.jpg'
import foxCard from 'assets/fox-card.jpg'
import pigeonCard from 'assets/piegeon-card.jpg'
import owlCard from 'assets/owl-card.jpg'

export const modules = [
  {
    id: 'projects',
    name: 'Projects',
    title: 'Gorealla',
    subtitle: 'Projects / Site Operations',
    icon: 'folder_open',
    iconColor: '#1976D2',
    imageUrl: gorillaFace,
    cardImage: gorillaCard,
    route: '/projects/dashboard',
    description: 'The Commander on Site. Manages DPRs, manpower, materials, handovers through simple voice commands and real-time dashboards.',
    enabled: true
  },
  {
    id: 'purchase',
    name: 'Purchase',
    title: 'Squirrel',
    subtitle: 'Purchase / Work Order',
    icon: 'shopping_cart',
    iconColor: '#F57C00',
    imageUrl: squirrelFace,
    cardImage: squirrelCard,
    route: '/purchase/dashboard',
    description: 'Fast, Precise, and Always on Time. From vendor onboarding to GRN tracking — ensures procurement flows smoothly, every day.',
    enabled: true
  },
  {
    id: 'sales',
    name: 'Sales',
    title: 'Eagle',
    subtitle: 'Sales / CRM',
    icon: 'point_of_sale',
    iconColor: '#7B1FA2',
    imageUrl: eagleFace,
    cardImage: eagleCard,
    route: '/sales/dashboard',
    description: 'Eyes on Every Lead. Categorizes, tracks leads, visits, closures, and inventory with AI follow-ups that never forget.',
    enabled: true
  },
  {
    id: 'finance',
    name: 'Finance',
    title: 'Fox',
    subtitle: 'Finance & Accounts',
    icon: 'account_balance',
    iconColor: '#388E3C',
    imageUrl: foxFace,
    cardImage: foxCard,
    route: '/finance/dashboard',
    description: 'Smart. Sharp. Always in Balance. Integrates with Tally, automates reconciliations, and gives instant financial clarity.',
    enabled: true
  },
  {
    id: 'liaison',
    name: 'Liaison',
    title: 'Pigeon',
    subtitle: 'Liaison / Approvals',
    icon: 'approval',
    iconColor: '#0097A7',
    imageUrl: pigeonFace,
    cardImage: pigeonCard,
    route: '/liaison/dashboard',
    description: 'Your Messenger in Every Department. Tracks permissions, RERA filings, and compliance milestones — keeping every project audit-ready.',
    enabled: true
  },
  {
    id: 'legal',
    name: 'Legal',
    title: 'Owl',
    subtitle: 'Legal / Documentation',
    icon: 'gavel',
    iconColor: '#5D4037',
    imageUrl: owlFace,
    cardImage: owlCard,
    route: '/legal/dashboard',
    description: 'Wise. Watchful. Always Protected. Manages contracts, agreements, and legal workflows with version control and digital signatures.',
    enabled: true
  }
]

/**
 * Get all enabled modules
 * @returns {Array} Array of enabled modules
 */
export function getEnabledModules() {
  return modules.filter(module => module.enabled !== false)
}

/**
 * Get module by ID
 * @param {string} moduleId - Module identifier
 * @returns {Object|undefined} Module object or undefined
 */
export function getModuleById(moduleId) {
  return modules.find(module => module.id === moduleId)
}

/**
 * Get module by route
 * @param {string} route - Route path
 * @returns {Object|undefined} Module object or undefined
 */
export function getModuleByRoute(route) {
  return modules.find(module => route.startsWith(module.route))
}

/**
 * Check if module is enabled
 * @param {string} moduleId - Module identifier
 * @returns {boolean} True if module is enabled
 */
export function isModuleEnabled(moduleId) {
  const module = getModuleById(moduleId)
  return module ? module.enabled !== false : false
}

export default {
  modules,
  getEnabledModules,
  getModuleById,
  getModuleByRoute,
  isModuleEnabled
}
