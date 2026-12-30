<template>
  <q-page
    class="chat-page"
    :class="{ 'chat-page--dark': $q.dark.isActive }"
  >
    <!-- Header -->
    <div class="chat-header">
      <div class="row items-center q-gutter-sm" @click="openNodeDetails" style="cursor: pointer;">
        <!-- Avatar/Icon -->
        <q-avatar size="40px">
          <img :src="chatAvatar" :alt="chatTitle" />
        </q-avatar>

        <!-- Title -->
        <div class="chat-header__title">
          <div class="chat-header__title-main">{{ chatTitle }}</div>
          <div v-if="chatPath" class="chat-header__title-path">{{ chatPath }}</div>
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
      :node-name="chatTitle"
      :node-path="chatPath"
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
import { ref } from 'vue'
import { useQuasar } from 'quasar'
import NodeDetailsDrawer from 'src/components/nodes/NodeDetailsDrawer.vue'

const $q = useQuasar()

// Props
// eslint-disable-next-line no-unused-vars
const props = defineProps({
  chatId: {
    type: String,
    default: null
  }
})

// State
const messageInput = ref('')
const chatTitle = ref('Project Alpha')
const chatPath = ref('Projects / Construction / Alpha')
const chatAvatar = ref('https://cdn.quasar.dev/img/avatar1.jpg')
const nodeId = ref('node-123-sample') // This should come from your actual node data
const showNodeDetails = ref(false)

// Methods
const showMenu = () => {
  // Menu opens via q-menu
}

const sendMessage = () => {
  if (messageInput.value.trim()) {
    console.log('Sending message:', messageInput.value)
    messageInput.value = ''
  }
}

const openNodeDetails = () => {
  showNodeDetails.value = true
}

const handleNodeUpdated = (data) => {
  console.log('Node updated:', data)
  // Handle node updates if needed (e.g., refresh data)
}

const handleOpenGallery = (nodeId) => {
  console.log('Open gallery for node:', nodeId)
  // TODO: Implement gallery modal/drawer
  $q.notify({
    message: 'Gallery clicked - To be implemented',
    color: 'info',
    position: 'top'
  })
}

const handleOpenNotes = (nodeId) => {
  console.log('Open notes for node:', nodeId)
  // TODO: Implement notes modal/drawer
  $q.notify({
    message: 'Notes clicked - To be implemented',
    color: 'info',
    position: 'top'
  })
}

const handleOpenTasks = (nodeId) => {
  console.log('Open tasks for node:', nodeId)
  // TODO: Implement tasks modal/drawer
  $q.notify({
    message: 'Tasks clicked - To be implemented',
    color: 'info',
    position: 'top'
  })
}

const handleOpenMembers = (nodeId) => {
  console.log('Open members for node:', nodeId)
  // TODO: Implement members modal/drawer
  $q.notify({
    message: 'Members clicked - To be implemented',
    color: 'info',
    position: 'top'
  })
}

const handleOpenTimeline = (nodeId) => {
  console.log('Open timeline for node:', nodeId)
  // TODO: Implement timeline modal/drawer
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
