# Task Manager – guide d'installation et d'explication

## 1) Le sujet
Application Android de gestion des tâches. Elle permet d'ajouter, afficher, modifier et supprimer des tâches. Les tâches créées par l'utilisateur sont conservées localement dans SQLite.

## 2) Ouvrir le projet
1. Décompresser `TaskManager_Projet_Complet.zip`.
2. Ouvrir Android Studio puis choisir **Open** et sélectionner le dossier `Tasks-master` (celui qui contient `settings.gradle`).
3. Attendre la fin de **Gradle Sync**.
4. Choisir un émulateur Android et cliquer sur **Run ▶**.
5. Une connexion Internet est nécessaire pour tester l'écran API REST. Le reste (CRUD SQLite) fonctionne hors ligne.

> Le projet fourni à l'origine utilise Android Gradle Plugin 7.1.1, Gradle 7.2 et Java 8 comme niveau de compatibilité du code. Si Android Studio propose une mise à jour automatique, ne l'acceptez pas avant d'avoir fait une copie du projet.

## 3) Organisation des fichiers

| Fichier | Rôle |
|---|---|
| `activities/SplashActivity.java` | Affiche l'écran de démarrage puis ouvre l'accueil. |
| `activities/MainActivity.java` | Affiche les tâches SQLite dans un `ListView`, gère le menu, les notifications et le BroadcastReceiver. |
| `activities/AddTaskActivity.java` | Formulaire d'ajout et validation du champ obligatoire. |
| `activities/UpdateTaskActivity.java` | Modification, suppression avec confirmation et partage d'une tâche. |
| `activities/ApiTasksActivity.java` | Appelle l'API REST, lit le JSON et affiche les résultats avec un `ArrayAdapter`. |
| `utils/TaskDatabase.java` | Classe `SQLiteOpenHelper` qui crée et manipule la table `task_table`. |
| `res/layout/activity_main.xml` | Interface d'accueil avec `LinearLayout`, `TextView`, `ListView` et bouton flottant. |
| `res/layout/activity_api_tasks.xml` | Interface de chargement API avec `ProgressBar` et `ListView`. |
| `res/menu/main_menu.xml` | Menu options : API, notification, partage, à propos. |
| `AndroidManifest.xml` | Déclare les activités et la permission Internet. |

## 4) Explication des notions importantes (Darija)

### Activity
Activity hiya écran f application. `MainActivity` hiya l'accueil, `AddTaskActivity` écran d'ajout, `UpdateTaskActivity` écran de modification, `ApiTasksActivity` écran dyal données réseau.

### Intent explicite
F `MainActivity`, fach kan-clickiw 3la tâche, kan-sifto Intent kay7ell `UpdateTaskActivity`. Kanmerrro m3ah `id` w `taskName` b `putExtra()`.

### Intent implicite
F `UpdateTaskActivity` w f menu dyal `MainActivity`, kansta3mlo `Intent.ACTION_SEND` bach npartagiw texte m3a application okhra (WhatsApp, Gmail...). Android kaykhtar l'application المناسبة.

### ListView + ArrayAdapter
`ListView` hiya liste li kat-affichi les tâches. `ArrayAdapter<String>` kayrbet `ArrayList<String>` b les lignes dyal ListView. `notifyDataSetChanged()` kat3awed t-affichi données mlli katbdel.

### SQLite et CRUD
`TaskDatabase` katwarreth `SQLiteOpenHelper`:
- **Create**: `addTask()` katzid ligne jdida.
- **Read**: `readAllTask()` katjib les tâches.
- **Update**: `updateData()` katbdel tâche b ID.
- **Delete**: `deleteOneRow()` katmse7 tâche b ID.

`Cursor` howa objet kaykhellina nqraw résultats dyal SQL. Khass nseddouh; f code kanst3mlo try-with-resources bach ytsed automatiquement.

### Menu et Dialog
`main_menu.xml` fih les choix dyal menu. `onOptionsItemSelected()` kat3الج choix li dar user. `AlertDialog` f suppression kaytlob confirmation 9bel ma يمسح.

### Multithreading + ProgressBar
F `ApiTasksActivity`, `ExecutorService` kaykhdem requête HTTP f thread secondaire. Ma khasch ndirou réseau f main/UI thread 7it y9der yjمد l'interface. Mlli katwsel réponse, `Handler(Looper.getMainLooper())` kayrje3 l'affichage l UI thread. `ProgressBar` katban waqt chargement w katkhtafi mlli ysalI.

### API REST + JSON
L'application katdir GET l `https://jsonplaceholder.typicode.com/todos?_limit=10`. Server kayrje3 JSON array. `JSONArray` w `JSONObject` kayqraw `title` w `completed`. Had données ghir exemple réseau; ma kattsajelch f SQLite local.

### API Android native : Notification
`NotificationManager` kayaffichi notification. F Android 8+ khas `NotificationChannel`. `PendingIntent` kay7edded achno ytra ila user clicka 3la notification.

### BroadcastReceiver
Mlli kanzido, kanmodifiw ola kanmse7o tâche, l'écran kaydir `sendBroadcast()` b action `ACTION_TASK_CHANGED`. `MainActivity` fih receiver kaytsenna had event w kay3awed ychargi liste. Receiver mregisteri ghir mlli Activity active (onStart/onStop).

### ViewGroups
F projet kaynin `LinearLayout` w `RelativeLayout` (zid 3lihom layouts okhrin f les écrans). Hado ViewGroups: kaynaddmo placement dyal widgets.

## 5) Cahier des charges – correspondance

| Exigence | Où la trouver / comment la montrer |
|---|---|
| Interfaces et widgets | `activity_main.xml`, `activity_add_task.xml`, `activity_update_task.xml`, `activity_api_tasks.xml` |
| Deux types de ViewGroup | `LinearLayout` f main/API, `RelativeLayout` f add/splash |
| ListView + ArrayAdapter | MainActivity et ApiTasksActivity |
| Plusieurs Activities + Intent explicite | MainActivity ouvre AddTaskActivity, UpdateTaskActivity et ApiTasksActivity |
| Transmission de données | `putExtra("id", ...)`, `putExtra("taskName", ...)` |
| Menu | `res/menu/main_menu.xml` et `onOptionsItemSelected()` |
| Dialog de confirmation | `UpdateTaskActivity.confirmDelete()` |
| Persistence + CRUD | `TaskDatabase.java` avec SQLite |
| Multithreading + ProgressBar | `ApiTasksActivity` : ExecutorService + Handler + ProgressBar |
| API Android native pertinente | NotificationManager + NotificationChannel |
| Intent implicite | ACTION_SEND pour partager texte/tâche |
| BroadcastReceiver | `ACTION_TASK_CHANGED` reçu dans MainActivity |
| Réseau, REST, JSON, erreurs | `ApiTasksActivity` et permission INTERNET |
| Validation | Vérification du champ vide avant insert/update |

## 6) Scénario de démonstration en soutenance
1. Lancer l'application et montrer Splash puis Main.
2. Ajouter une tâche avec un nom valide.
3. Essayer d'ajouter une tâche vide : l'application affiche une erreur de validation.
4. Cliquer sur une tâche, la modifier, puis enregistrer.
5. Supprimer une tâche et montrer le Dialog Oui/Non.
6. Fermer puis relancer l'application : les tâches doivent toujours être présentes (SQLite).
7. Ouvrir le menu et déclencher une notification.
8. Partager une tâche via le menu de partage de la tâche.
9. Ouvrir « Charger des tâches depuis API REST » avec Internet actif : montrer ProgressBar puis les éléments JSON.
10. Ajouter/modifier/supprimer une tâche et expliquer que le BroadcastReceiver actualise la liste.

## 7) Limites à connaître honnêtement
- L'API JSONPlaceholder est une API publique de démonstration. Les tâches affichées dans l'écran API sont des exemples distants, elles ne sont pas synchronisées avec les tâches SQLite de l'utilisateur.
- Le BroadcastReceiver est un receiver dynamique interne à l'application, déclenché par les événements de modification des tâches; ce n'est pas un receiver système de démarrage.
- La notification est déclenchée manuellement depuis le menu; il ne s'agit pas encore d'un système de rappels programmés par date.
- Le projet est préparé pour être ouvert dans Android Studio, mais le build doit être vérifié sur votre installation (version Android Gradle Plugin/SDK et accès aux dépendances). L'APK ne doit être annoncé comme testé qu'après un build et un essai sur émulateur.
