import type { ReactNode } from 'react';

interface ProfileSectionProps {
  title: string;
  children?: ReactNode;
}

export function ProfileSection({ title, children }: ProfileSectionProps) {
  return (
    <section>
      <h2 className=" text-2xl text-accent-foreground mb-3">{title}</h2>
      <div className="flex flex-col gap-3">{children}</div>
    </section>
  );
}
