# MobCaptains v3.5.0 by PuckiSilver
execute as @a[tag=ps-mob.fake_particles] at @s run function ps-mob:particles/as_captain
execute if entity @a[tag=ps-mob.fake_particles, limit=1] run schedule function ps-mob:zzz/fake_particles 2 replace
# MobCaptains v3.5.0 by PuckiSilver
