<template>
  <q-page
    class="chat-page"
    :class="{ 'chat-page--dark': $q.dark.isActive }"
  >
    <!-- Header -->
    <div class="chat-header">
      <div class="row items-center q-gutter-sm" @click="openNodeDetails" style="cursor: pointer;">
        <!-- Avatar with Initials -->
        <q-avatar
          size="40px"
          :color="$q.dark.isActive ? 'primary' : 'primary'"
          text-color="white"
          font-size="16px"
        >
          {{ nodeInitials }}
        </q-avatar>

        <!-- Title -->
        <div class="chat-header__title">
          <div class="chat-header__title-main">{{ nodeName || 'Loading...' }}</div>
          <div v-if="nodePath" class="chat-header__title-path">{{ nodePath }}</div>
        </div>
      </div>

      <!-- 3-dot menu -->
      <q-btn
        flat
        dense
        round
        icon="more_vert"
        @click="showMenu"
      >
        <q-menu>
          <q-list style="min-width: 200px">
            <q-item clickable v-close-popup @click="openNodeDetails">
              <q-item-section>View details</q-item-section>
            </q-item>
            <q-item clickable v-close-popup>
              <q-item-section>Mute notifications</q-item-section>
            </q-item>
            <q-item clickable v-close-popup>
              <q-item-section>Search messages</q-item-section>
            </q-item>
            <q-separator />
            <q-item clickable v-close-popup>
              <q-item-section>Clear chat</q-item-section>
            </q-item>
            <q-item clickable v-close-popup class="text-negative">
              <q-item-section>Delete chat</q-item-section>
            </q-item>
          </q-list>
        </q-menu>
      </q-btn>
    </div>

    <!-- Chat Content Area (empty for now) -->
    <div class="chat-content">
      <!-- Messages will go here -->
    </div>

    <!-- Footer Input Bar -->
    <div class="chat-footer">
      <q-btn
        flat
        dense
        round
        icon="add"
        class="chat-footer__btn"
      >
        <q-tooltip>Attach</q-tooltip>
      </q-btn>

      <q-input
        v-model="messageInput"
        dense
        outlined
        placeholder="Type a message"
        class="chat-footer__input"
        :bg-color="$q.dark.isActive ? 'grey-9' : 'grey-2'"
        @keyup.enter="sendMessage"
      />

      <q-btn
        flat
        dense
        round
        icon="mic"
        class="chat-footer__btn"
      >
        <q-tooltip>Voice message</q-tooltip>
      </q-btn>
    </div>

    <!-- Node Details Drawer -->
    <NodeDetailsDrawer
      v-model="showNodeDetails"
      :node-id="nodeId"
      :node-name="nodeName"
      :node-path="nodePath"
      :project-users="projectUsers"
      @node-updated="handleNodeUpdated"
      @open-gallery="handleOpenGallery"
      @open-notes="handleOpenNotes"
      @open-tasks="handleOpenTasks"
      @open-members="handleOpenMembers"
      @open-timeline="handleOpenTimeline"
    />
  </q-page>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useQuasar } from 'quasar'
import { useRoute } from 'vue-router'
import { useProjectStore } from 'stores/project'
import { useProjectUsers } from 'src/composables/useProjectUsers'
import NodeDetailsDrawer from 'src/components/nodes/NodeDetailsDrawer.vue'

const $q = useQuasar()
const route = useRoute()
const projectStore = useProjectStore()

// Use composable for project users
const { projectUsers, isLoadingUsers, fetchUsersAndStakeholders } = useProjectUsers()

// Get nodeId from route params (in URL)
const nodeId = computed(() => route.params.nodeId)

// Node data from state or API
const nodeName = ref(history.state.nodeName || '')
const nodePath = ref(history.state.nodePath || '')
const isLoadingNode = ref(false)

// State
const messageInput = ref('')
const showNodeDetails = ref(false)

// Computed: Extract initials from node name
const nodeInitials = computed(() => {
  const name = nodeName.value
  if (!name || name === 'Loading...') return '?'

  const words = name.trim().split(/\s+/)
  if (words.length === 1) {
    return words[0].substring(0, 2).toUpperCase()
  }
  return (words[0][0] + words[words.length - 1][0]).toUpperCase()
})

// Fetch node details if not available from navigation state
onMounted(async () => {
  if (!nodeName.value && nodeId.value) {
    await fetchNodeDetails()
  }
})

// Watch for route changes (when clicking different nodes)
watch(() => route.params.nodeId, async (newNodeId, oldNodeId) => {
  if (newNodeId && newNodeId !== oldNodeId) {
    // Update from history state if available
    nodeName.value = history.state.nodeName || ''
    nodePath.value = history.state.nodePath || ''

    // If state doesn't have data, fetch from API
    if (!nodeName.value) {
      await fetchNodeDetails()
    }
  }
})

// Fetch node details from API
const fetchNodeDetails = async () => {
  isLoadingNode.value = true
  try {
    // Use the store's fetchNode method which handles caching
    const node = await projectStore.fetchNode(nodeId.value)

    nodeName.value = node.nodeName

    console.log('Node data:', node)
    console.log('Store nodePath:', projectStore.nodePath)

    const pathArray = typeof node.treePath === 'string'
      ? JSON.parse(node.treePath)
      : node.treePath
    nodePath.value = pathArray.map(p => p.nodeName).join(' > ')
  } catch (error) {
    console.error('Failed to fetch node details:', error)
    $q.notify({
      message: 'Failed to load node details',
      color: 'negative',
      position: 'top'
    })
  } finally {
    isLoadingNode.value = false
  }
}

const sendMessage = () => {
  if (messageInput.value.trim()) {
    console.log('Sending message:', messageInput.value)
    messageInput.value = ''
  }
}

const openNodeDetails = async () => {
  showNodeDetails.value = true

  // Fetch project users when drawer opens (if not already loaded)
  if (projectUsers.value.length === 0 && !isLoadingUsers.value) {
    await fetchUsersAndStakeholders()
  }
}

const handleNodeUpdated = async (data) => {
  console.log('Node updated:', data)
  // Refresh node details
  await fetchNodeDetails()
}

const handleOpenGallery = (nodeId) => {
  console.log('Open gallery for node:', nodeId)
  $q.notify({
    message: 'Gallery clicked - To be implemented',
    color: 'info',
    position: 'top'
  })
}

const handleOpenNotes = (nodeId) => {
  console.log('Open notes for node:', nodeId)
  $q.notify({
    message: 'Notes clicked - To be implemented',
    color: 'info',
    position: 'top'
  })
}

const handleOpenTasks = (nodeId) => {
  console.log('Open tasks for node:', nodeId)
  $q.notify({
    message: 'Tasks clicked - To be implemented',
    color: 'info',
    position: 'top'
  })
}

const handleOpenMembers = (nodeId) => {
  console.log('Open members for node:', nodeId)
  $q.notify({
    message: 'Members clicked - To be implemented',
    color: 'info',
    position: 'top'
  })
}

const handleOpenTimeline = (nodeId) => {
  console.log('Open timeline for node:', nodeId)
  $q.notify({
    message: 'Timeline clicked - To be implemented',
    color: 'info',
    position: 'top'
  })
}
</script>

<style lang="scss" scoped>
.chat-page {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #ffffff;
  transition: background-color 0.3s ease;

  &--dark {
    background-color: #0b141a;
  }
}

.chat-header {
  position: sticky;
  top: 0;
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background-color: #f0f2f5;
  border-bottom: 1px solid #e0e0e0;
  flex-shrink: 0;

  .chat-page--dark & {
    background-color: #1f2c33;
    border-bottom-color: #2a3942;
  }

  &__title {
    display: flex;
    flex-direction: column;
    overflow: hidden;
    flex: 1;
    min-width: 0; // Important for text-overflow to work

    &-main {
      font-size: 16px;
      font-weight: 500;
      color: #111b21;
      line-height: 1.3;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;

      .chat-page--dark & {
        color: #e9edef;
      }
    }

    &-path {
      font-size: 13px;
      color: #667781;
      line-height: 1.2;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;

      .chat-page--dark & {
        color: #8696a0;
      }
    }
  }
}

.chat-content {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  background-color: #efeae2;

  .chat-page--dark & {
    background-color: #0b141a;
  }

  /* Custom scrollbar */
  &::-webkit-scrollbar {
    width: 6px;
  }

  &::-webkit-scrollbar-track {
    background: transparent;
  }

  &::-webkit-scrollbar-thumb {
    background: #bdbdbd;
    border-radius: 4px;

    .chat-page--dark & {
      background: #555555;
    }
  }
}

.chat-footer {
  position: sticky;
  bottom: 0;
  z-index: 100;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  background-color: #f0f2f5;
  border-top: 1px solid #e0e0e0;
  flex-shrink: 0;

  .chat-page--dark & {
    background-color: #1f2c33;
    border-top-color: #2a3942;
  }

  &__input {
    flex: 1;

    :deep(.q-field__control) {
      border-radius: 8px;
      min-height: 40px;
    }

    :deep(.q-field__native) {
      color: #111b21;

      .chat-page--dark & {
        color: #e9edef;
      }
    }
  }

  &__btn {
    color: #54656f;

    .chat-page--dark & {
      color: #8696a0;
    }
  }
}
</style>
