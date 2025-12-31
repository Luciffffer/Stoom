import CosmeticList from '@/components/layout/cosmetics/cosmetic-list.tsx';

export default function Cosmetics() {
  return (
    <div className="px-6 mt-9 pb-24 flex flex-col gap-12 *:w-full">
      <div className="flex justify-between mx-auto max-w-7xl -mb-3">
        <h1 className="text-4xl font-bold tracking-wide">Cosmetics</h1>
      </div>
      <section className="max-w-7xl mx-auto">
        <CosmeticList title="Avatar frames" />
      </section>
    </div>
  );
}
