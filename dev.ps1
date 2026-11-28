clear
javac -cp "src/lib/*" -d out src/*.java
java --enable-native-access=ALL-UNNAMED -cp "out;src/lib/*" Main