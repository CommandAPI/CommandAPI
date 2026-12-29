compileBukkitNMSCommonVersion() {
	echo "Compiling NMS_Common for Spigot $1..."
	./gradlew :commandapi-bukkit-nms-common:clean :commandapi-bukkit-nms-common:build -PbukkitNMSCommon="$2" --quiet
}

compileBukkitMojangCommonVersion() {
	echo "Compiling NMS_Mojang_Common for Spigot $1..."
	./gradlew :commandapi-bukkit-mojang-common:clean :commandapi-bukkit-mojang-common:build -PbukkitMojangCommon="$2" --quiet
}

compileBukkit26CommonVersion() {
	echo "Compiling NMS_26_Common for Spigot $1..."
	./gradlew :commandapi-bukkit-26-common:clean :commandapi-bukkit-26-common:build -Pbukkit26Common="$2" --quiet
}

compileSpigot26CommonVersion() {
	echo "Compiling SpigotNMS_26_Common for Spigot $1..."
	./gradlew :commandapi-spigot-26-common:clean :commandapi-spigot-26-common:build -Pspigot26Common="$2" --quiet
}

compileBukkitNMSCommonVersion "1.20 and 1.20.1" "1.20.1"
compileBukkitNMSCommonVersion "1.20.2" "1.20.2"
compileBukkitNMSCommonVersion "1.20.3 and 1.20.4" "1.20.4"
compileBukkitNMSCommonVersion "1.20.5 and 1.20.6" "1.20.6"
compileBukkitNMSCommonVersion "1.21 and 1.21.1" "1.21.1"
compileBukkitNMSCommonVersion "1.21.2 and 1.21.3" "1.21.3"
compileBukkitNMSCommonVersion "1.21.4" "1.21.4"
compileBukkitNMSCommonVersion "1.21.5" "1.21.5"
compileBukkitNMSCommonVersion "1.21.6 and 1.21.7 and 1.21.8" "1.21.6"
compileBukkitNMSCommonVersion "1.21.9 and 1.21.10" "1.21.9"
compileBukkitNMSCommonVersion "1.21.11" "1.21.11"

compileBukkitMojangCommonVersion "26.1" "26.1"
compileBukkitMojangCommonVersion "26.2" "26.2"
compileBukkitMojangCommonVersion "26.3" "26.3"
compileBukkitMojangCommonVersion "26.4" "26.4"

compileBukkit26CommonVersion "26.1" "26.1"
compileBukkit26CommonVersion "26.2" "26.2"
compileBukkit26CommonVersion "26.3" "26.3"

compileSpigot26CommonVersion "26.1" "26.1"
compileSpigot26CommonVersion "26.2" "26.2"
compileSpigot26CommonVersion "26.3" "26.3"
compileSpigot26CommonVersion "26.4" "26.4"