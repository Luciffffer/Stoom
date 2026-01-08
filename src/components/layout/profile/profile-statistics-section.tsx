import type { User } from '@/model/user.ts';
import { useEffect, useState } from 'react';
import { Skeleton } from '@/components/ui/skeleton.tsx';
import ErrorState from '@/components/layout/play/error-state.tsx';

interface ProfileStatisticsSectionProps {
  user?: User;
}

const config = {
  baseUrl:
    window._env_?.VITE_KIBANA_BASE_URL ||
    import.meta.env.VITE_KIBANA_BASE_URL ||
    '/kibana/app',
  dashboardId:
    window._env_?.VITE_KIBANA_DASHBOARD_ID ||
    import.meta.env.VITE_KIBANA_DASHBOARD_ID,
};

export default function ProfileStatisticsSection({
  user,
}: ProfileStatisticsSectionProps) {
  const dashboardUrl =
    user?.id && config.baseUrl
      ? `${config.baseUrl}/dashboards#/view/${config.dashboardId}` +
        `?_g=(filters:!(),refreshInterval:(pause:!t,value:60000),time:(from:now-1y%2Fd,to:now))` +
        `&_a=(filters:!((query:(match_phrase:(user.id:'${user.id}')))))`
      : null;

  console.log('loading dashboard for user:', user?.id, 'url:', dashboardUrl);

  const [iframeError, setIframeError] = useState(false);
  const [iframeKey, setIframeKey] = useState(0);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    if (!dashboardUrl) {
      setIsLoading(false);
      return;
    }

    setIframeError(false);
    setIsLoading(true);

    // Set a timeout to detect if iframe fails to load
    const timeoutId = setTimeout(() => {
      setIsLoading(false);
      setIframeError(true);
    }, 120000); // 120 seconds timeout

    return () => clearTimeout(timeoutId);
  }, [dashboardUrl, iframeKey]);

  const handleIframeLoad = () => {
    setIsLoading(false);
    setIframeError(false);
  };

  const handleRetry = () => {
    setIframeKey(prev => prev + 1);
  };

  const handleIframeError = () => {
    setIsLoading(false);
    setIframeError(true);
  };

  return (
    <section className="w-full bg-muted rounded-lg h-[calc(100vh-4.5rem)]">
      {isLoading && <Skeleton className="w-full h-full" />}
      {iframeError || !dashboardUrl ? (
        <ErrorState handleRetry={handleRetry} />
      ) : (
        <iframe
          key={iframeKey}
          src={dashboardUrl}
          title="Kibana Dashboard"
          className="w-full h-full border-0 rounded-lg bg-muted"
          allow="fullscreen; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
          allowFullScreen
          onLoad={handleIframeLoad}
          onError={handleIframeError}
          style={{ display: isLoading ? 'none' : 'block' }}
        />
      )}
    </section>
  );
}
