package rentwear;

import java.io.File;

import org.apache.catalina.Context;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;

/**
 * Titik masuk: menyalakan Tomcat tertanam lalu memasang aplikasi di http://localhost:8080.
 * Dijalankan dengan: mvn   (atau tombol Run pada main() ini). Jangan diubah.
 * Alternatif: berkas .war hasil "mvn package" bisa juga di-deploy ke Tomcat 9 biasa.
 */
public class Server {

    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;

        Tomcat tomcat = new Tomcat();
        tomcat.setPort(port);
        tomcat.setBaseDir("target/tomcat");
        tomcat.getConnector();

        // folder berisi WEB-INF/views, style.css, img/ ...
        Context ctx = tomcat.addWebapp("", new File("src/main/webapp").getAbsolutePath());
        // supaya Tomcat memakai class path yang sama (perlu saat dijalankan lewat mvn)
        ctx.setParentClassLoader(Server.class.getClassLoader());

        // class hasil kompilasi (servlet @WebServlet ditemukan dari sini)
        WebResourceRoot resources = new StandardRoot(ctx);
        resources.addPreResources(new DirResourceSet(resources, "/WEB-INF/classes",
                new File("target/classes").getAbsolutePath(), "/"));
        ctx.setResources(resources);

        tomcat.start();
        System.out.println("Started RentWear -> http://localhost:" + port);
        tomcat.getServer().await();
    }
}
