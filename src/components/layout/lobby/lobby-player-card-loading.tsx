import { Spinner } from '@/components/ui/spinner.tsx';

export function LoadingLobbyPlayerCard() {
  return (
    <div className="flex flex-col items-center justify-center rounded-md bg-black/30 p-9 gap-6 h-68 w-44">
      <Spinner className="text-green-500 w-20 h-full object-cover" />
    </div>
  );
}
