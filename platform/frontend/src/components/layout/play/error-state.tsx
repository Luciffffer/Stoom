import { Button } from '@/components/ui/button';
import { AlertCircle, RefreshCw } from 'lucide-react';

interface ErrorStateProps {
  handleRetry: () => void;
}

function ErrorState({ handleRetry }: ErrorStateProps) {
  return (
    <div
      className="w-full h-full bg-muted rounded-lg flex flex-col items-center justify-center 
                text-muted-foreground p-6 text-center border-2 border-dashed"
    >
      <AlertCircle className="w-12 h-12 mb-4 text-destructive" />
      <h3 className="text-xl font-bold text-foreground mb-4">
        Connection Failed
      </h3>
      <p className="mb-6 max-w-md">
        We couldn't connect to the game server. It might be offline or blocked
        by your network.
      </p>
      <Button onClick={handleRetry} variant="outline">
        <RefreshCw className="w-4 h-4 mr-2" />
        Try Again
      </Button>
    </div>
  );
}

export default ErrorState;
