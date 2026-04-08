<template>
  <view class="page-shell">
    <view class="panel" style="margin-bottom: 20rpx;">
      <text class="muted">A栋 1单元 101</text>
      <view class="title" style="margin-top: 12rpx;">王业主，欢迎回来</view>
      <text class="muted" style="display: block; margin-top: 10rpx;">待缴账单 2 笔，待处理工单 1 笔</text>
    </view>

    <view class="grid" style="margin-bottom: 20rpx;">
      <navigator class="tile" url="/pages/bill/index">
        <text class="muted">在线缴费</text>
        <text class="title">780 元</text>
      </navigator>
      <navigator class="tile" url="/pages/work-order/index">
        <text class="muted">报事报修</text>
        <text class="title">2 条</text>
      </navigator>
    </view>

    <view class="panel">
      <text class="title" style="font-size: 34rpx;">社区公告</text>
      <view style="margin-top: 20rpx; display: grid; gap: 18rpx;">
        <view class="tile">
          <text>关于清明假期保洁安排的通知</text>
          <text class="muted">节日期间将增加公共区域保洁频次，请各位住户保持楼道畅通。</text>
        </view>
        <view class="tile">
          <text>停车场东区施工提醒</text>
          <text class="muted">本周六 08:00-18:00 进行地面划线维护，请提前挪车。</text>
        </view>
      </view>
    </view>
  </view>
</template>
