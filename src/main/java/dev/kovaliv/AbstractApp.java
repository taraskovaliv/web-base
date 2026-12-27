package dev.kovaliv;

import dev.kovaliv.services.DefaultUserValidation;
import dev.kovaliv.services.UserValidation;
import dev.kovaliv.view.AbstractRoute;
import dev.kovaliv.view.Base;
import dev.kovaliv.view.BasicPages;
import dev.kovaliv.view.def.GetNav;
import dev.kovaliv.view.def.Head;
import dev.kovaliv.view.def.Nav;
import io.javalin.Javalin;
import io.javalin.http.ContentType;
import io.javalin.http.Context;
import io.javalin.http.staticfiles.Location;
import j2html.TagCreator;
import j2html.tags.DomContent;
import j2html.tags.specialized.HtmlTag;
import j2html.tags.specialized.NavTag;
import lombok.SneakyThrows;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public abstract class AbstractApp extends AbstractRoute {

    private final UserValidation userValidation = userValidation();

    public Javalin javalin() {
        Nav.setNav(nav());
        Head.addAdditionalTags(defaultHeadAdditionalTags());
        Base.Page.setUserValidation(userValidation);
        Javalin app = Javalin.create(conf -> conf.staticFiles.add("/static", Location.CLASSPATH))
                .get("/error", ctx -> error(ctx, errorPage(ctx)))
                .get("/success", ctx -> success(ctx, successPage(ctx)))
                .get("/sitemap.xml", AbstractApp::sitemap)
                .get("/sitemap-1.xml", ctx -> sitemap(ctx, 1))
                .get("/sitemap-2.xml", ctx -> sitemap(ctx, 2))
                .get("/sitemap-3.xml", ctx -> sitemap(ctx, 3))
                .get("/robots.txt", AbstractApp::robotsTxt);
        addEndpoints(app);
        return app;
    }

    protected GetNav nav() {
        return new GetNav() {
            @Override
            public NavTag nav(String lang, boolean isAuth) {
                return TagCreator.nav();
            }
        };
    }

    /**
     * Page for /error. Override to render it in the app's own design;
     * "title", "error", "back_path" and "back_text" are in the session attributes.
     */
    protected HtmlTag errorPage(Context ctx) {
        return BasicPages.getError(ctx);
    }

    /**
     * Page for /success. Override to render it in the app's own design;
     * "title", "message", "description", "back_path" and "back_text" are in the session attributes.
     */
    protected HtmlTag successPage(Context ctx) {
        return BasicPages.getSuccess(ctx);
    }

    protected List<DomContent> defaultHeadAdditionalTags() {
        return List.of();
    }

    protected UserValidation userValidation() {
        return new DefaultUserValidation();
    }

    protected boolean authenticate(Context ctx) {
        return userValidation.authenticate(ctx);
    }

    protected boolean isAuthenticated(Context ctx) {
        return userValidation.isAuthenticated(ctx);
    }

    @SneakyThrows
    private static void sitemap(Context ctx) {
        ctx.result(Files.readAllBytes(Path.of("sitemap.xml")))
                .contentType(ContentType.XML);
    }

    @SneakyThrows
    private void sitemap(@NotNull Context ctx, int i) {
        Path path = Path.of("sitemap-%d.xml".formatted(i));
        if (Files.exists(path)) {
            ctx.result(Files.readAllBytes(path))
                    .contentType(ContentType.XML);
            return;
        }
        sitemap(ctx);
    }

    @SneakyThrows
    private static void robotsTxt(@NotNull Context context) {
        context.result(Files.readAllBytes(Path.of("robots.txt")))
                .contentType(ContentType.TEXT_PLAIN);
    }
}
