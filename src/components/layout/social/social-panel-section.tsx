import type { ReactNode } from 'react';

interface SocialPanelSectionProps {
  title: string;
  children?: ReactNode;
}

export function SocialPanelSection({
  title,
  children,
}: SocialPanelSectionProps) {
  return (
    <section>
      <h4 className="text-muted-foreground text-lg mb-3">{title}</h4>
      <div className="flex flex-col gap-1">{children}</div>
    </section>
  );
}
