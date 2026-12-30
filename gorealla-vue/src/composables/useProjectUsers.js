import { ref } from 'vue'
import userService from 'src/services/api/user.service'
import stakeholderService from 'src/services/api/stakeholder.service'

/**
 * Composable for fetching and managing project users and stakeholders
 * Combines internal users and external stakeholders into a unified list
 * for use in mentions, assignments, and other user selection features
 */
export function useProjectUsers() {
  const projectUsers = ref([])
  const isLoadingUsers = ref(false)
  const usersError = ref(null)

  /**
   * Fetches both users and stakeholders and combines them into a single array
   * Uses Promise.allSettled to handle partial failures gracefully
   * @returns {Promise<Array>} Combined array of users and stakeholders
   */
  const fetchUsersAndStakeholders = async () => {
    isLoadingUsers.value = true
    usersError.value = null

    try {
      const [usersResponse, stakeholdersResponse] = await Promise.allSettled([
        userService.getAllUsers(),
        stakeholderService.getAllStakeholders()
      ])

      const combinedUsers = []

      // Process internal users
      if (usersResponse.status === 'fulfilled' && usersResponse.value.success) {
        const users = usersResponse.value.data.content || []
        users.forEach(user => {
          combinedUsers.push({
            recCode: user.recCode,
            name: user.fullName,
            userRole: user.userRole || 'User',
            email: user.email,
            mobileNumber: user.mobileNumber,
            type: 'User'
          })
        })
      } else if (usersResponse.status === 'rejected') {
        console.error('Failed to fetch users:', usersResponse.reason)
      }

      // Process stakeholders
      if (stakeholdersResponse.status === 'fulfilled' && stakeholdersResponse.value.success) {
        const stakeholders = stakeholdersResponse.value.data.content || []
        stakeholders.forEach(stakeholder => {
          combinedUsers.push({
            recCode: stakeholder.recCode,
            name: stakeholder.contactPersonName,
            userRole: 'Stakeholder',
            email: stakeholder.emailId,
            mobileNumber: stakeholder.mobileNumber,
            companyName: stakeholder.companyName,
            type: 'Stakeholder'
          })
        })
      } else if (stakeholdersResponse.status === 'rejected') {
        console.error('Failed to fetch stakeholders:', stakeholdersResponse.reason)
      }

      // Sort alphabetically by name
      combinedUsers.sort((a, b) => a.name.localeCompare(b.name))

      projectUsers.value = combinedUsers
      return combinedUsers

    } catch (error) {
      console.error('Unexpected error fetching users and stakeholders:', error)
      usersError.value = error
      return []
    } finally {
      isLoadingUsers.value = false
    }
  }

  /**
   * Refreshes the users list
   */
  const refreshUsers = async () => {
    await fetchUsersAndStakeholders()
  }

  /**
   * Finds a user by recCode
   * @param {string} recCode - User or stakeholder recCode
   * @returns {Object|null} User object or null if not found
   */
  const getUserByRecCode = (recCode) => {
    return projectUsers.value.find(user => user.recCode === recCode) || null
  }

  /**
   * Filters users by role
   * @param {string} role - Role to filter by
   * @returns {Array} Filtered users
   */
  const getUsersByRole = (role) => {
    return projectUsers.value.filter(user => user.userRole === role)
  }

  return {
    projectUsers,
    isLoadingUsers,
    usersError,
    fetchUsersAndStakeholders,
    refreshUsers,
    getUserByRecCode,
    getUsersByRole
  }
}
