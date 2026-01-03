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
  size?: 'sm' | 'md' | 'lg';
}

export default function EmptyStateMessage({
  icon: Icon,
  title,
  description,
  buttonText,
  onButtonClick,
  className = '',
  fullWidth = false,
  size = 'lg',
}: EmptyStateMessageProps) {
  const sizeClasses = {
    sm: {
      icon: 'w-5 h-5',
      iconContainer: 'p-2',
      title: 'text-base text-muted-foreground',
      description: 'text-xs max-w-xs opacity-50',
      padding: 'py-6',
    },
    md: {
      icon: 'w-7 h-7',
      iconContainer: 'p-3.5',
      title: 'text-lg',
      description: 'text-sm max-w-md',
      padding: 'py-12',
    },
    lg: {
      icon: 'w-8 h-8',
      iconContainer: 'p-4',
      title: 'text-lg',
      description: 'text-sm max-w-sm',
      padding: 'py-16',
    },
  };

  const currentSize = sizeClasses[size];

  const content = (
    <>
      <div
        className={`rounded-full bg-muted ${currentSize.iconContainer} mb-4`}
      >
        <Icon className={`${currentSize.icon} text-muted-foreground`} />
      </div>
      <p className={`${currentSize.title} font-medium text-foreground mb-1`}>
        {title}
      </p>
      <p
        className={`${currentSize.description} text-muted-foreground text-center mb-6`}
      >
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
          className={`w-full flex flex-col items-center justify-center ${currentSize.padding} px-4 ${className}`}
        >
          {content}
        </div>
      </li>
    );
  }

  return (
    <div
      className={`w-full flex flex-col items-center justify-center ${currentSize.padding} px-4 ${className}`}
    >
      {content}
    </div>
  );
}
