import type { ReactNode } from 'react';

interface SocialPanelSectionProps {
  title: string;
  children?: ReactNode;
  className?: string;
}

export function SocialPanelSection({
  title,
  children,
  className = '',
}: SocialPanelSectionProps) {
  return (
    <section className={`mb-4 flex flex-col ${className}`}>
      <h4 className="text-muted-foreground text-lg mb-3">{title}</h4>
      <div className="flex-1 flex flex-col gap-0.25 overflow-y-auto">
        {children}
      </div>
    </section>
  );
}
