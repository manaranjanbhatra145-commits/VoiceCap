import { Capacitor } from "@capacitor/core";
import { App as CapApp } from "@capacitor/app";
import { Network } from "@capacitor/network";
import { SplashScreen } from "@capacitor/splash-screen";
import { StatusBar, Style } from "@capacitor/status-bar";

export function isNativeCapacitor(): boolean {
  return Capacitor.isNativePlatform();
}

export async function initCapacitorChrome(isDark: boolean): Promise<void> {
  if (!isNativeCapacitor()) return;
  try {
    await StatusBar.setStyle({ style: isDark ? Style.Dark : Style.Light });
    await StatusBar.setBackgroundColor({ color: isDark ? "#070A10" : "#EEF2FF" });
    await SplashScreen.hide();
  } catch {
    // Safe no-op on browsers or unsupported platforms
  }
}

export function subscribeConnectivity(onChange: (online: boolean) => void): () => void {
  const browserOnlineHandler = () => onChange(true);
  const browserOfflineHandler = () => onChange(false);

  window.addEventListener("online", browserOnlineHandler);
  window.addEventListener("offline", browserOfflineHandler);

  let capListener: { remove: () => Promise<void> } | null = null;
  if (isNativeCapacitor()) {
    Network.getStatus()
      .then((status) => onChange(status.connected))
      .catch(() => {});
    Network.addListener("networkStatusChange", (status) => {
      onChange(status.connected);
    })
      .then((handle) => {
        capListener = handle;
      })
      .catch(() => {});
  }

  return () => {
    window.removeEventListener("online", browserOnlineHandler);
    window.removeEventListener("offline", browserOfflineHandler);
    if (capListener) {
      capListener.remove().catch(() => {});
    }
  };
}

export function subscribeAndroidBackButton(onBack: () => boolean): () => void {
  if (!isNativeCapacitor()) return () => {};
  let handle: { remove: () => Promise<void> } | null = null;

  CapApp.addListener("backButton", () => {
    const handled = onBack();
    if (!handled) {
      CapApp.exitApp().catch(() => {});
    }
  })
    .then((h) => {
      handle = h;
    })
    .catch(() => {});

  return () => {
    if (handle) {
      handle.remove().catch(() => {});
    }
  };
}
