import { Button } from '@/components/ui/button';
import type { LucideIcon } from 'lucide-react';

interface EmptyStateMessageProps {
  icon: LucideIcon;
  title: string;
  description?: string;
  buttonText?: string;
  onButtonClick?: () => void;
  className?: string;
  fullWidth?: boolean;
}

export default function EmptyStateMessage({
  icon: Icon,
  title,
  description,
  buttonText,
  onButtonClick,
  className = '',
  fullWidth = false,
}: EmptyStateMessageProps) {
  const content = (
    <>
      <div className="rounded-full bg-muted p-4 mb-4">
        <Icon className="w-8 h-8 text-muted-foreground" />
      </div>
      <p className="text-lg font-medium text-foreground mb-1">{title}</p>
      <p className="text-sm text-muted-foreground text-center max-w-sm mb-6">
        {description}
      </p>
      {buttonText && onButtonClick && (
        <Button onClick={onButtonClick} variant="default">
          {buttonText}
        </Button>
      )}
    </>
  );

  // For grid layouts, we want the empty state to span the full width of the grid
  if (fullWidth) {
    return (
      <li className="col-span-full">
        <div
          className={`w-full flex flex-col items-center justify-center py-16 px-4 ${className}`}
        >
          {content}
        </div>
      </li>
    );
  }

  return (
    <div
      className={`w-full flex flex-col items-center justify-center py-16 px-4 ${className}`}
    >
      {content}
    </div>
  );
}
