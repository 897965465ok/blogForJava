<script lang='ts' setup>
import {onBeforeMount, onMounted, reactive, toRefs, watchEffect} from 'vue';
import {useStore} from '@/stores'
import {useRoute, useRouter} from 'vue-router';
import i18n from '@/i18n';

const {t, locale} = i18n.global
/**
 * 仓库
 */
const store = useStore();
/**
 * 路由对象
 */
const route = useRoute();
/**
 * 路由实例
 */
const router = useRouter();
//console.log('1-开始创建组件-setup')
/**
 * 数据部分
 */
const data = reactive({})
onBeforeMount(() => {
  //console.log('2.组件挂载页面之前执行----onBeforeMount')
})
onMounted(() => {
  //console.log('3.-组件挂载到页面之后执行-------onMounted')
})
watchEffect(() => {
})
// 使用toRefs解构
// let { } = { ...toRefs(data) } 
defineExpose({
  ...toRefs(data)
})


function changeLanuage(lang: string) {
  let lanuages = lang as any
  locale.value = lanuages;
  localStorage.setItem('lang', lang);
}
</script>

<template>
  <el-dropdown trigger="click">
    <button class="tool-btn" type="button" title="切换语言">
      <el-icon :size="18">
        <SetUp />
      </el-icon>
    </button>
    <template #dropdown>
      <el-dropdown-menu>
        <el-dropdown-item @click="changeLanuage('zh')">中文</el-dropdown-item>
        <el-dropdown-item @click="changeLanuage('en')">English</el-dropdown-item>
      </el-dropdown-menu>
    </template>
  </el-dropdown>
</template>

<style lang='scss' scoped>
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