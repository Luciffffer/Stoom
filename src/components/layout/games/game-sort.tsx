import {
  Select,
  SelectContent,
  SelectGroup,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { useGameFilter } from '@/context/game-filter/hook';

function GameSort() {
  const { sortOption, setSortOption } = useGameFilter();

  return (
    <Select
      defaultValue="newest"
      onValueChange={setSortOption}
      value={sortOption || 'newest'}
    >
      <SelectTrigger>
        <SelectValue />
      </SelectTrigger>
      <SelectContent align="end">
        <SelectGroup>
          <SelectItem value="newest">Newest</SelectItem>
          <SelectItem value="oldest">Oldest</SelectItem>
          <SelectItem value="a-z">A-Z</SelectItem>
          <SelectItem value="z-a">Z-A</SelectItem>
        </SelectGroup>
      </SelectContent>
    </Select>
  );
}

export default GameSort;
