<script setup>
  import { useI18n } from 'vue-i18n';
  import { legalLinks, shopLinks } from '../menu/navigation';
  import BrandLogo from '../menu/BrandLogo.vue';
  import { useAuthStore } from '@/stores/auth.store';
  import FooterSocialNetworks from './FooterSocialNetworks.vue';
  import StripeLogo from './StripeLogo.vue';

  const { t } = useI18n();
  const year = new Date().getFullYear();
  const authStore = useAuthStore();
  const lastMergedPullRequest = __LAST_MERGED_PR__;
  const pullRequestUrl = `https://github.com/eolivier/flexstore/pull/${lastMergedPullRequest}`;
</script>

<template>
  <v-footer color="footer" class="footer pt-10 pb-6">
    <v-container class="py-0">
      <v-row>
        <v-col cols="12" md="5">
          <BrandLogo class="mb-3" name-class="" />
          <p class="text-body-2 footer-muted">{{ t('footer.tagline') }}</p>
          <FooterSocialNetworks />
        </v-col>
        <v-col cols="6" md="4">
          <div class="text-overline footer-muted mb-2">{{ t('nav.shop') }}</div>
          <router-link
            v-for="link in shopLinks"
            :key="link.to"
            :to="link.to"
            class="footer-link d-block text-body-2 mb-1"
          >
            {{ t(link.label) }}
          </router-link>
        </v-col>
        <v-col cols="6" md="3">
          <div class="text-overline footer-muted mb-2">Flexstore</div>
          <router-link to="/about" class="footer-link d-block text-body-2 mb-1">{{
            t('nav.about')
          }}</router-link>
          <router-link
            v-for="link in legalLinks"
            :key="link.to"
            :to="link.to"
            class="footer-link d-block text-body-2 mb-1"
          >
            {{ t(link.label) }}
          </router-link>
          <template v-if="authStore.isAuthenticated">
            <router-link to="/orders" class="footer-link d-block text-body-2 mb-1">{{
              t('nav.orders')
            }}</router-link>
            <router-link to="/user-profile" class="footer-link d-block text-body-2 mb-1">{{
              t('nav.account')
            }}</router-link>
          </template>
        </v-col>
      </v-row>
      <v-divider class="my-6" />
      <StripeLogo class="mb-3" />
      <div class="text-caption footer-muted">© {{ year }} Flexstore. {{ t('footer.rights') }}</div>
      <div v-if="lastMergedPullRequest" class="text-caption footer-muted">
        {{ t('footer.lastMergedPullRequest') }} :
        <a :href="pullRequestUrl" target="_blank" rel="noopener" class="footer-link">#{{ lastMergedPullRequest }}</a>
      </div>
    </v-container>
  </v-footer>
</template>

<style scoped>
  .footer {
    flex: 0 0 auto;
  }
  .footer-muted {
    opacity: 0.72;
  }
  .footer-link {
    color: inherit;
    opacity: 0.72;
    text-decoration: none;
  }
  .footer-link:hover {
    opacity: 1;
  }
</style>
