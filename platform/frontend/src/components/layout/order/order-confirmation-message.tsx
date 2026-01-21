import {
  CheckCircle2,
  XCircle,
  Timer,
  Ban,
  ExternalLinkIcon,
} from 'lucide-react';
import { Button } from '@/components/ui/button.tsx';

interface OrderConfirmationMessageProps {
  status: 'PENDING' | 'PAID' | 'FAILED' | 'CANCELED';
  checkoutUrl?: string;
}

const STATUS_MAP = {
  PAID: {
    title: 'Thank you for your purchase!',
    description: "We've received your payment successfully.",
    icon: CheckCircle2,
    iconClass: 'text-success',
    textClass: 'text-success',
  },
  FAILED: {
    title: 'Payment Failed',
    description: 'Something went wrong. Please try again.',
    icon: XCircle,
    iconClass: 'text-destructive',
    textClass: 'text-destructive',
  },
  CANCELED: {
    title: 'Payment Canceled',
    description: 'Your payment was canceled. No charges were made.',
    icon: Ban,
    iconClass: 'text-warning',
    textClass: 'text-warning',
  },
  PENDING: {
    title: 'Payment Pending',
    description: 'Your checkout session is still active.',
    icon: Timer,
    iconClass: 'text-blue-500',
    textClass: 'text-blue-600',
  },
} as const;

export default function OrderConfirmationMessage({
  status,
  checkoutUrl,
}: OrderConfirmationMessageProps) {
  const config = STATUS_MAP[status];
  const Icon = config.icon;

  return (
    <div className="flex flex-col items-center gap-4 p-6 text-center">
      <Icon className={`w-16 h-16 ${config.iconClass}`} />
      <div>
        <h3 className={`text-xl font-bold ${config.textClass}`}>
          {config.title}
        </h3>
        <p className="text-muted-foreground">{config.description}</p>
      </div>
      {checkoutUrl && status === 'PENDING' && (
        <Button asChild variant="default" size="lg">
          <a
            href={checkoutUrl}
            target="_blank"
            rel="noopener noreferrer"
            className="flex items-center gap-2"
          >
            <ExternalLinkIcon /> Go to checkout page
          </a>
        </Button>
      )}
    </div>
  );
}
