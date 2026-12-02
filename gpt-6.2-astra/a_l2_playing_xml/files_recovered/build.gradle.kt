import groovy.json.JsonSlurper
import java.net.URL
import javax.imageio.ImageIO
plugins { id("com.android.application") version "8.5.2"; id("org.jetbrains.kotlin.android") version "1.9.24" }
val assetsDir = layout.buildDirectory.dir("generated/playerRes").get().asFile
val cover = assetsDir.resolve("drawable-nodpi/husn.png")
val reference = rootProject.file("reference.png")
if (!cover.exists() || reference.exists() && reference.lastModified() > cover.lastModified()) {
    cover.parentFile.mkdirs()
    val image = if (reference.exists()) {
        val src = ImageIO.read(reference)
        src.getSubimage(18 * src.width / 286, 64 * src.height / 581, 246 * src.width / 286, 246 * src.height / 581)
    } else {
        val json = JsonSlurper().parse(URL("https://itunes.apple.com/search?term=anuv%20jain%20husn&country=IN&entity=song&limit=10")) as Map<*, *>
        val song = (json["results"] as List<*>).filterIsInstance<Map<*, *>>().firstOrNull { it["trackName"].toString().equals("Husn", true) && it["artistName"].toString().contains("Anuv Jain", true) } ?: error("未找到发行封面，请在根目录提供 reference.png")
        ImageIO.read(URL(song["artworkUrl100"].toString().replace("100x100bb", "600x600bb")))
    }
    check(ImageIO.write(image, "png", cover))
}
android { namespace = "com.example.husn"; compileSdk = 34; defaultConfig { applicationId = "com.example.husn"; minSdk = 26; targetSdk = 34; versionCode = 1; versionName = "1.0" }; buildFeatures { viewBinding = true }; sourceSets["main"].res.srcDir(assetsDir) }
dependencies { implementation("androidx.constraintlayout:constraintlayout:2.1.4"); implementation("androidx.recyclerview:recyclerview:1.3.2") }