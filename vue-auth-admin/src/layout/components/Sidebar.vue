<template>
  <el-menu
    :default-active="activeMenu"
    :collapse="isCollapse"
    :collapse-transition="false"
    background-color="transparent"
    text-color="rgba(255,255,255,0.75)"
    active-text-color="#fff"
    router
  >
    <template v-for="item in menus" :key="item.id">
      <el-sub-menu v-if="item.children?.length" :index="item.path">
        <template #title>
          <el-icon v-if="item.icon"><component :is="item.icon" /></el-icon>
          <span>{{ item.meta?.title }}</span>
        </template>
        <el-menu-item
          v-for="child in item.children"
          :key="child.id"
          :index="child.path"
        >
          <template #title>{{ child.meta?.title }}</template>
        </el-menu-item>
      </el-sub-menu>
      <el-menu-item v-else :index="item.path">
        <el-icon v-if="item.icon"><component :is="item.icon" /></el-icon>
        <template #title>{{ item.meta?.title }}</template>
      </el-menu-item>
    </template>
  </el-menu>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const props = defineProps({
  menus: { type: Array, default: () => [] },
  isCollapse: { type: Boolean, default: false },
})

const route = useRoute()
const activeMenu = computed(() => route.path)
</script>

<style>
.el-menu-item.is-active {
  background: rgba(255,255,255,0.15) !important;
  border-right: 3px solid rgba(255,255,255,0.9);
}
.el-menu-item:hover, .el-sub-menu__title:hover {
  background: rgba(255,255,255,0.08) !important;
}
.el-sub-menu.is-active > .el-sub-menu__title {
  color: #fff !important;
}
.el-menu--collapse .el-menu-item.is-active {
  border-right: none;
}
</style>
