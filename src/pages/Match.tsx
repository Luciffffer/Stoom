import MatchContent from '@/components/match-content';
import { MatchProvider } from '@/contexts/match-context-provider';
import { useParams } from 'react-router';

function MatchPage() {
  const { ticket } = useParams();

  if (!ticket) {
    return <div>Invalid ticket</div>;
  }

  return (
    <MatchProvider ticket={ticket}>
      <MatchContent />
    </MatchProvider>
  );
}

export default MatchPage;
