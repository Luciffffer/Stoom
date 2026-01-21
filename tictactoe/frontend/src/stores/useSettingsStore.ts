import { create } from "zustand";

interface SettingsStore {
    soundEnabled: boolean;
    toggleSound: () => void;
}

export const useSettingsStore = create<SettingsStore>((set) => ({
    soundEnabled: localStorage.getItem("soundEnabled") !== "false",
    toggleSound: () =>
        set((state) => {
            const newValue = !state.soundEnabled;
            localStorage.setItem("soundEnabled", String(newValue));
            return { soundEnabled: newValue };
        }),
}));
