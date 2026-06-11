<template>
  <view class="empty">
    <view class="empty-icon">📭</view>
    <text class="empty-title">{{ title || '暂无数据' }}</text>
    <text class="empty-desc" v-if="description">{{ description }}</text>
  </view>
</template>
<script setup>
defineProps({ title: String, description: String })
</script>
<style scoped>
.empty { display:flex; flex-direction:column; align-items:center; padding:80rpx 0; }
.empty-icon { font-size:80rpx; margin-bottom:24rpx; }
.empty-title { font-size:30rpx; color:#666; font-weight:500; }
.empty-desc { font-size:26rpx; color:#999; margin-top:12rpx; }
</style>
