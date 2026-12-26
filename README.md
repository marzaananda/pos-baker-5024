# Tugas besar PBO semester ganjil

## npm 5024 [Toko Roti dan Kue (Bakery)]

cara cek koneksi database

```
cd /d/pos-baker-5024
rm -rf out
javac -cp "lib/*" -d out src/com/oleholehpos/config/DatabaseConnection.java src/com/oleholehpos/Main.java
java -cp "out;lib/*" com.oleholehpos.Main
```

cara run app
```
cd /d/pos-baker-5024
rm -rf out
javac -cp "lib/*" -d out $(find src -name "*.java")
java -cp "out;lib/*" com.oleholehpos.Main
```
