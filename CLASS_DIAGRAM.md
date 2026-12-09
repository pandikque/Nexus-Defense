classDiagram
direction LR

class GameObject {
  <<abstract>>
  -double x
  -double y
  +GameObject(double x, double y)
  +update(double deltaTime) void*
  +getX() double
  +getY() double
  +setPosition(double x, double y) void
}
class Player {
  -int playerId
  -String username
  -int credits
  -int score
  +Player(int playerId, String username)
  +Player(int playerId, String username, int credits)
  +addCredits(int amount) void
  +spendCredits(int amount) boolean
  +addScore(int points) void
  +setScore(int score) void
  +getPlayerId() int
  +getUsername() String
  +getCredits() int
  +getScore() int
}
class Tower {
  <<abstract>>
  -double damage
  -double range
  -int level
  -double attackCooldown
  -double cooldownRemaining
  +attack(Enemy target) void*
  +attackTargets(List~Enemy~ enemies) void
  +getTowerType() String*
  +setAttackCooldown(double cooldown) void
  +canAttack() boolean
  +resetAttackCooldown() void
  +isInRange(Enemy target) boolean
  +upgrade() void
}
class Enemy {
  <<abstract>>
  -double hp
  -double speed
  -double slowMultiplier
  -double slowDuration
  +applySlow(double multiplier, double duration) void
  +move(double deltaTime) void*
  +takeDamage(double damage) void
  +getHp() double
  +getSpeed() double
  +isDead() boolean
  #moveTowards(double targetX, double targetY, double deltaTime) void
  +getCreditReward() int*
  +getScoreReward() int*
}
class Projectile {
  -Enemy target
  -double speed
  -double damage
  -boolean hit
  +update(double deltaTime) void
  +isHit() boolean
}
class NexusCore {
  -double hp
  -double maxHp
  +takeDamage(double damage) void
  +heal(double amount) void
  +isDestroyed() boolean
  +getHp() double
  +getMaxHp() double
}
class PulseTurret
class RocketLauncher {
  -double splashRadius
  +attackArea(Enemy target, List~Enemy~ enemies) void
  +getSplashRadius() double
}
class TeslaTower {
  -int maxTargets
  +attackChain(List~Enemy~ enemies) void
  +getMaxTargets() int
}
class IceTower {
  -double slowMultiplier
  -double slowDuration
  +getSlowMultiplier() double
  +getSlowDuration() double
}
class ScoutDrone
class AssaultBot
class HeavyMech

GameObject <|-- Tower
GameObject <|-- Enemy
GameObject <|-- Projectile
GameObject <|-- NexusCore
Tower <|-- PulseTurret
Tower <|-- RocketLauncher
Tower <|-- TeslaTower
Tower <|-- IceTower
Enemy <|-- ScoutDrone
Enemy <|-- AssaultBot
Enemy <|-- HeavyMech

class Attackable {
  <<interface>>
  +attack(Enemy target) void
}
class Upgradable {
  <<interface>>
  +upgrade() void
}
class Damageable {
  <<interface>>
  +takeDamage(double damage) void
}
Attackable <|.. Tower
Upgradable <|.. Tower
Damageable <|.. Enemy
Damageable <|.. NexusCore

class GameController {
  -GameManager gameManager
  -TowerController towerController
  +startGame() void
  +update(double deltaTime) void
  +buyTower(String towerType, double x, double y) boolean
  +prepareResume(int completedWave) void
  +getEnemiesSnapshot() List~Enemy~
  +getDifficulty() String
}
class TowerController {
  -Player player
  -EconomyManager economyManager
  -TowerFactory towerFactory
  -List~Tower~ towers
  +buyTower(String towerType, double x, double y) boolean
  +buyTowerOrThrow(String towerType, double x, double y) void
  +getTowers() List~Tower~
  +getTowerCounts() Map~String,Integer~
}
class GameManager {
  -Player player
  -NexusCore nexusCore
  -WaveManager waveManager
  -EconomyManager economyManager
  -CollisionManager collisionManager
  -ScoreDAO scoreDAO
  -boolean gameOver
  -boolean scoreSaveAttempted
  +startGame() void
  +update(double deltaTime, List~Tower~ towers) void
  +getEnemiesSnapshot() List~Enemy~
  +prepareResume(int completedWave) void
  +getDifficulty() String
  -saveFinalScore() void
}
class WaveManager {
  -int currentWave
  -int enemiesToSpawn
  -double spawnTimer
  -double spawnInterval
  -String difficulty
  -List~Enemy~ enemies
  -EnemyFactory enemyFactory
  +startNextWave() void
  +update(double deltaTime) void
  +getEnemies() List~Enemy~
  +getCurrentWave() int
  +isWaveFinished() boolean
  +getEnemiesToSpawn() int
  +getDifficulty() String
  +setCurrentWaveBeforeStart(int completedWave) void
}
class EconomyManager {
  +getTowerCost(String towerType) int
  +purchaseTower(Player player, String towerType) boolean
  +giveReward(Player player, int amount) void
}
class CollisionManager {
  +checkProjectileCollision(Projectile projectile, Enemy enemy) boolean
  +checkEnemyReachedNexus(Enemy enemy, double nexusX, double nexusY) boolean
}
class TowerFactory {
  +createTower(String towerType, double x, double y) Tower
}
class EnemyFactory {
  +createEnemy(String enemyType, double x, double y, double targetX, double targetY) Enemy
}

GameController --> GameManager
GameController --> TowerController
TowerController --> Player
TowerController --> TowerFactory
TowerController --> EconomyManager
TowerController o-- Tower : towers
GameManager --> Player
GameManager --> NexusCore
GameManager --> WaveManager
GameManager --> CollisionManager
GameManager --> ScoreDAO
GameManager ..> Tower : update parameter
WaveManager --> EnemyFactory
WaveManager o-- Enemy : enemies
TowerFactory ..> Tower
EnemyFactory ..> Enemy
Tower ..> Enemy : attacks
CollisionManager ..> Projectile
CollisionManager ..> Enemy

class PlayerDAO {
  +addPlayer(String username) Player
  +getPlayerById(int playerId) Player
  +getPlayerByUsername(String username) Player
  +getAllPlayers() List~Player~
  +updateUsername(int playerId, String username) boolean
  +updateCredits(int playerId, int credits) boolean
  +deletePlayer(int playerId) boolean
  +findPlayerOrThrow(String username) Player
}
class ScoreDAO {
  +saveScore(int playerId, int score, int waveReached) boolean
  +getPlayerScores(int playerId) List~Score~
  +getHighestScore(int playerId) int
  +getLeaderboard() List~Score~
}
class Score {
  -int scoreId
  -int playerId
  -String username
  -int score
  -int waveReached
  -Timestamp createdAt
}
class DatabaseConnection {
  -String URL
  -String USER
  -String PASSWORD
  +getConnection() Connection
}
PlayerDAO ..> Player
ScoreDAO ..> Score
PlayerDAO ..> DatabaseConnection
ScoreDAO ..> DatabaseConnection

class GameFrame
class GamePanel
GameFrame --> GameController
GameFrame --> PlayerDAO
GameFrame --> ScoreDAO
GameFrame --> SaveManager
GamePanel --> GameController

class SaveManager {
  +save(GameSaveData data) void
  +load() GameSaveData
  +hasSave() boolean
}
class GameSaveData {
  -int playerId
  -String username
  -int credits
  -int score
  -String difficulty
  -int wave
  -List~SavedTower~ towers
}
class SavedTower {
  -String type
  -double x
  -double y
}
SaveManager ..> GameSaveData
GameSaveData o-- SavedTower

class AppException {
  <<exception>>
}
class InvalidPlayerException
class InsufficientCreditsException
class DataAccessException
AppException <|-- InvalidPlayerException
AppException <|-- InsufficientCreditsException
AppException <|-- DataAccessException
TowerController ..> InsufficientCreditsException
TowerController ..> InvalidPlayerException
PlayerDAO ..> DataAccessException
PlayerDAO ..> InvalidPlayerException
