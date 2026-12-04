import { describe, expect, it } from 'vitest';
import { mount } from '@vue/test-utils';
import StripeLogo from './StripeLogo.vue';
import { vuetify, i18n } from '@/test/setup';

describe('StripeLogo.vue', () => {
  it('should show the logo of Stripe linking to its website', () => {
    // Act
    const wrapper = mount(StripeLogo, { global: { plugins: [vuetify, i18n] } });
    // Assert
    expect(wrapper.find('a').attributes('href')).toBe('https://stripe.com');
    expect(wrapper.find('svg').attributes('aria-label')).toBe('Stripe');
  });
});
