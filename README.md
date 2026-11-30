# O(n) Repeat

A music playlist manager built in Java with hand-written data structures.

The app loads 2,000 songs from `data/songs.csv` into our own data structures (a generic singly linked list and an AVL tree), and lets the user browse, search, add, and remove songs, create playlists, and control playback from a Swing interface.

## Team
- Will Brenneman: data layer (dataset, Song class, CSV loader)
- Alejandra Ocando: core structures (SinglyLinkedList, AVLTree)
- Tamana Osmani: algorithms (merge sort, title search, shuffle)
- Betul Bayindir: user interface and testing

## Build and run
Requires Java 11 or newer.

```
javac -d out src/*.java
cp data/songs.csv out/
jar cfe O-n-Repeat.jar MainMenu -C out .
java -jar O-n-Repeat.jar
```

Run the tests with `java -cp out TestDriver`.
