/*
 * Copyright (c) 2026, Oracle and/or its affiliates. All rights reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.  Oracle designates this
 * particular file as subject to the "Classpath" exception as provided
 * by Oracle in the LICENSE file that accompanied this code.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * version 2 for more details (a copy is included in the LICENSE file that
 * accompanied this code).
 *
 * You should have received a copy of the GNU General Public License version
 * 2 along with this work; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * Please contact Oracle, 500 Oracle Parkway, Redwood Shores, CA 94065 USA
 * or visit www.oracle.com if you need additional information or have any
 * questions.
 */

package test.javafx.css;

import java.lang.module.Configuration;
import java.lang.module.ModuleFinder;
import java.net.URI;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CyclicBarrier;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.fail;

public class StyleablePropertyClassInitTest {

    private static final List<String> CLASSES = List.of(
        "javafx.css.StyleableBooleanProperty",
        "javafx.css.StyleableDoubleProperty",
        "javafx.css.StyleableFloatProperty",
        "javafx.css.StyleableIntegerProperty",
        "javafx.css.StyleableLongProperty",
        "javafx.css.StyleableObjectProperty",
        "javafx.css.StyleableStringProperty");

    /**
     * Two threads that initialized two of these classes at the same time deadlocked. It happened when
     * a control was created outside the FX thread while the FX thread loaded the user agent stylesheet.
     */
    @Test
    public void concurrentInitializationDoesNotDeadlock() throws Exception {
        ClassLoader loader = newGraphicsLayerLoader();
        CyclicBarrier start = new CyclicBarrier(CLASSES.size());
        Queue<Throwable> failures = new ConcurrentLinkedQueue<>();
        List<Thread> threads = new ArrayList<>();
        for (String name : CLASSES) {
            Thread thread = new Thread(() -> {
                try {
                    start.await();
                    Class<?> type = Class.forName(name, true, loader);
                    assertSame(loader, type.getClassLoader());
                } catch (Throwable t) {
                    failures.add(t);
                }
            }, name);
            // A deadlocked thread never ends, it must not keep the test JVM alive
            thread.setDaemon(true);
            threads.add(thread);
            thread.start();
        }

        for (Thread thread : threads) {
            thread.join(10_000);
            assertFalse(thread.isAlive(), "deadlock while initializing " + thread.getName());
        }
        Throwable failure = failures.peek();
        if (failure != null) {
            fail(failure);
        }
    }

    // Other tests have already initialized the classes in this JVM, so this test initializes new
    // copies of them, from javafx.graphics loaded again in a new module layer.
    private static ClassLoader newGraphicsLayerLoader() {
        ModuleLayer boot = ModuleLayer.boot();
        URI location = boot.configuration().findModule("javafx.graphics").orElseThrow()
                .reference().location().orElseThrow();
        Configuration configuration = boot.configuration().resolve(
                ModuleFinder.of(Path.of(location)), ModuleFinder.of(), Set.of("javafx.graphics"));
        return boot.defineModulesWithOneLoader(configuration, ClassLoader.getSystemClassLoader())
                .findLoader("javafx.graphics");
    }
}
