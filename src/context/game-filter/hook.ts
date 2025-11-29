import { useContext } from "react";
import { GameFilterContext } from "./context";

export function useGameFilter() {
  const context = useContext(GameFilterContext);
  if (!context) {
    throw new Error('useGameFilter must be used within a GameFilterProvider');
  }
  return context;
}