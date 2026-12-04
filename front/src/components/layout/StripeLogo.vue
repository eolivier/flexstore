<script setup lang="ts">
  import { useI18n } from 'vue-i18n';

  const { t } = useI18n();
</script>

<template>
  <a
    href="https://stripe.com"
    target="_blank"
    rel="noopener noreferrer"
    class="stripe-logo d-inline-flex align-center ga-2 text-caption"
    :aria-label="t('footer.paymentsBy')"
  >
    <span>{{ t('footer.paymentsBy') }}</span>
    <svg viewBox="0 0 60 25" width="60" height="25" role="img" aria-label="Stripe">
      <text
        x="0"
        y="19"
        font-family="Helvetica, Arial, sans-serif"
        font-size="22"
        font-weight="700"
        fill="currentColor"
      >
        stripe
      </text>
    </svg>
  </a>
</template>

<style scoped>
  .stripe-logo {
    color: inherit;
    opacity: 0.72;
    text-decoration: none;
  }
  .stripe-logo:hover {
    opacity: 1;
  }
</style>
