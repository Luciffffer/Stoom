//package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.gameinstance;
//
//import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
//import be.kdg.ipj3.platform.backend.game.gameregistry.domain.gameinstance.GameInstance;
//import be.kdg.ipj3.platform.backend.game.gameregistry.domain.gameinstance.GameInstanceId;
//import be.kdg.ipj3.platform.backend.game.gameregistry.domain.gameinstance.GameInstanceRepository;
//import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.gameinstance.redis.RedisGameInstanceEntity;
//import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.gameinstance.redis.SpringDataRedisGameInstanceRepository;
//import org.springframework.stereotype.Repository;
//
//import java.util.List;
//import java.util.Optional;
//import java.util.stream.Collectors;
//import java.util.stream.StreamSupport;
//
//@Repository
//public class RedisGameInstanceRepository implements GameInstanceRepository {
//
//    private final SpringDataRedisGameInstanceRepository springDataRepository;
//
//    public RedisGameInstanceRepository(SpringDataRedisGameInstanceRepository springDataRepository) {
//        this.springDataRepository = springDataRepository;
//    }
//
//    // SELECT
//
//    @Override
//    public Optional<GameInstance> findById(GameInstanceId id) {
//        return springDataRepository.findById(id.value())
//                .map(RedisGameInstanceEntity::toDomain);
//    }
//
//    @Override
//    public List<GameInstance> findByGameId(GameId gameId) {
//        return springDataRepository.findByGameId(gameId.value())
//                .stream()
//                .map(RedisGameInstanceEntity::toDomain)
//                .toList();
//    }
//
//    @Override
//    public List<GameInstance> findAll() {
//        return StreamSupport.stream(springDataRepository.findAll().spliterator(), false)
//                .map(RedisGameInstanceEntity::toDomain)
//                .collect(Collectors.toList());
//    }
//
//    // INSERT / UPDATE
//
//    @Override
//    public void save(GameInstance entity) {
//        RedisGameInstanceEntity redisEntity = RedisGameInstanceEntity.fromDomain(entity);
//        springDataRepository.save(redisEntity);
//    }
//
//    // DELETE
//
//    @Override
//    public void delete(GameInstance entity) {
//        springDataRepository.deleteById(entity.getId().value());
//    }
//
//}
