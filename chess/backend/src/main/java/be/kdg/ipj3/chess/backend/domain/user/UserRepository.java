package be.kdg.ipj3.chess.backend.domain.user;

import be.kdg.ipj3.chess.backend.domain.EntityRepository;

import java.util.List;

public interface UserRepository extends EntityRepository<User, UserId> {
    List<User> findTopByEloDesc(long limit, long offset);
    long findRank(UserId userId);
}
