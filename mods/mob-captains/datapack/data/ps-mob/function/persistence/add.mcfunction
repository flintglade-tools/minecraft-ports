# MobCaptains v3.5.0 by PuckiSilver
data modify entity @s PersistenceRequired set value 1b
$execute store result score @s ps-mob.persistence run schedule function ps-mob:persistence/remove $(time) append
# MobCaptains v3.5.0 by PuckiSilver
