<template>
  <view class="page-shell">
    <view class="panel">
      <text class="title" style="font-size: 34rpx;">我的账单</text>
      <view style="margin-top: 24rpx; display: grid; gap: 16rpx;">
        <view class="tile">
          <text>物业费 BILL202603001</text>
          <text class="muted">应缴金额 480.00 元 · 状态：未支付</text>
        </view>
        <view class="tile">
          <text>停车费 BILL202603002</text>
          <text class="muted">应缴金额 300.00 元 · 状态：已逾期</text>
        </view>
        <view class="tile">
          <text>支持微信 / 支付宝沙箱支付</text>
          <text class="muted">后端已预留支付下单接口，可接真实支付网关。</text>
        </view>
      </view>
    </view>
  </view>
</template>
