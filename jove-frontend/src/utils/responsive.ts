import type { App } from "vue";
import Storage from "responsive-storage";
import { routerArrays } from "@/layout/types";
import { responsiveStorageNameSpace } from "@/config";

export const injectResponsiveStorage = (app: App, config: PlatformConfigs) => {
  const nameSpace = responsiveStorageNameSpace();
  const storedLayout = Storage.getData("layout", nameSpace) ?? {};
  const storedConfigure = Storage.getData("configure", nameSpace) ?? {};

  const layout = {
    ...storedLayout,
    layout: config.Layout ?? "vertical",
    theme: storedLayout.theme ?? config.Theme ?? "light",
    darkMode: storedLayout.darkMode ?? config.DarkMode ?? false,
    sidebarStatus: storedLayout.sidebarStatus ?? config.SidebarStatus ?? true,
    epThemeColor: storedLayout.epThemeColor ?? config.EpThemeColor ?? "#409EFF",
    themeColor: storedLayout.themeColor ?? config.Theme ?? "light",
    overallStyle: storedLayout.overallStyle ?? config.OverallStyle ?? "light"
  };

  const configure = {
    ...storedConfigure,
    grey: storedConfigure.grey ?? config.Grey ?? false,
    weak: storedConfigure.weak ?? config.Weak ?? false,
    hideTabs: storedConfigure.hideTabs ?? config.HideTabs ?? false,
    hideFooter: storedConfigure.hideFooter ?? config.HideFooter ?? true,
    showLogo: storedConfigure.showLogo ?? config.ShowLogo ?? true,
    showModel: storedConfigure.showModel ?? config.ShowModel ?? "smart",
    multiTagsCache: config.MultiTagsCache ?? false,
    stretch: storedConfigure.stretch ?? config.Stretch ?? false
  };

  const configObj = Object.assign(
    {
      layout,
      configure
    },
    configure.multiTagsCache
      ? {
          tags: Storage.getData("tags", nameSpace) ?? routerArrays
        }
      : {
          tags: routerArrays
        }
  );

  app.use(Storage, { nameSpace, memory: configObj });
};
