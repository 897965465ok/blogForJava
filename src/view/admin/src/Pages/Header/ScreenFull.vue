<template>
  <button class="tool-btn" type="button" title="全屏切换" @click="handleFullScreen">
    <el-icon :size="18">
      <FullScreen />
    </el-icon>
  </button>
</template>

<script lang="ts" setup>
import screenfull from 'screenfull'

const handleFullScreen = () => {
  if (screenfull.isEnabled) {
    screenfull.toggle()
  }
}
</script>

<style lang="scss" scoped>
.tool-btn {
  width: 36px;
  height: 36px;
  border: 0;
  border-radius: 10px;
  background: transparent;
  color: #475569;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: background-color 0.2s ease, color 0.2s ease;

  &:hover {
    background-color: #f1f5f9;
    color: #4f46e5;
  }
}
</style>
