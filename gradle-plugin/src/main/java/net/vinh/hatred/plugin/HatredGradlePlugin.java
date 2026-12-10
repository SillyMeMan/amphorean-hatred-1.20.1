package net.vinh.hatred.plugin;

import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.tasks.compile.JavaCompile;
import org.jetbrains.annotations.NotNull;

public class HatredGradlePlugin implements Plugin<Project> {
    @Override
    public void apply(@NotNull Project target) {
        target.getTasks().withType(JavaCompile.class).configureEach(task ->
                task.getOptions().getCompilerArgs().add(
                "-Ahatred.projectDir=" + target.getProjectDir().getAbsolutePath()
        ));

        target.getPluginManager().withPlugin("java", javaPlugin -> {
            Project processor = target.getRootProject().findProject(":processor");

            if (processor != null) {
                target.getDependencies().add(
                        "annotationProcessor",
                        processor
                );
            }
        });
    }
}