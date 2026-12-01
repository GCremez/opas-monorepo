// Thin PostHog wrapper. One module-level client so non-React code (zustand stores,
// the axios interceptor) can emit events without a hook. We deliberately do NOT use
// PostHogProvider / autocapture / session replay: this app shows scanned government
// letters, and autocapture or replay would ship that on-screen text (PII) to PostHog.
//
// Config comes from EXPO_PUBLIC_* env vars, which Expo inlines into the bundle at
// build time. With no key set (e.g. local dev), every call is a safe no-op.
//
// GDPR: users are in Finland — default to the EU cloud, never US.
import PostHog from 'posthog-react-native';
import * as SecureStore from 'expo-secure-store';

// PostHog only accepts JSON-serializable property values (no `undefined`).
type Props = Record<string, string | number | boolean | null>;

let client: PostHog | null = null;

const KEY = process.env.EXPO_PUBLIC_POSTHOG_KEY;
const HOST = process.env.EXPO_PUBLIC_POSTHOG_HOST || 'https://eu.i.posthog.com';

// The person can switch usage data off under Profile (ePrivacy / GDPR). Remembered on
// the device; while it is off nothing is captured or identified.
const OPT_OUT_KEY = 'analytics_opt_out';
let enabled = true;

export async function isAnalyticsEnabled(): Promise<boolean> {
  try {
    return (await SecureStore.getItemAsync(OPT_OUT_KEY)) !== '1';
  } catch {
    return true;
  }
}

export async function setAnalyticsEnabled(on: boolean): Promise<void> {
  enabled = on;
  try {
    await SecureStore.setItemAsync(OPT_OUT_KEY, on ? '0' : '1');
  } catch {
    // Still applied for this session.
  }
  if (!client) return;
  if (on) {
    await client.optIn();
  } else {
    await client.optOut();
  }
}

export function initAnalytics(): void {
  void isAnalyticsEnabled().then((on) => {
    enabled = on;
    if (!on) void client?.optOut();
  });
  if (client || !KEY) return;
  client = new PostHog(KEY, {
    host: HOST,
    // Batch and flush on our terms; keep it modest so beta events arrive promptly.
    flushAt: 20,
    flushInterval: 10_000,
    // App lifecycle (open/background) is useful and PII-free; leave it on.
    captureAppLifecycleEvents: true,
  });
}

export function identify(userId: string, properties?: Props): void {
  if (!enabled) return;
  client?.identify(userId, properties);
}

export function track(event: string, properties?: Props): void {
  // Stamp platform on every event so mobile vs any future web/back-end events are
  // distinguishable in PostHog. NEVER pass name/email/document content here.
  if (!enabled) return;
  client?.capture(event, { ...properties, platform: 'mobile' });
}

export function reset(): void {
  client?.reset();
}

export function flush(): void {
  client?.flush();
}
