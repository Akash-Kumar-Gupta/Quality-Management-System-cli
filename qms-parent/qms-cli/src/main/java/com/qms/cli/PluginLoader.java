package com.qms.cli;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.qms.rules.spi.QualityRuleProvider;

import java.lang.module.Configuration;
import java.lang.module.ModuleFinder;
import java.nio.file.Path;
import java.util.List;
import java.util.ServiceLoader;
import java.util.stream.Collectors;

public final class PluginLoader {
    private static final Logger log = LogManager.getLogger(PluginLoader.class);

    private PluginLoader(){}

    public static List<QualityRuleProvider> loadProviders(Path pluginsDir) {
        try {
            ModuleFinder finder = ModuleFinder.of(pluginsDir);
            ModuleLayer parent = ModuleLayer.boot();
            Configuration config = parent.configuration().resolve(finder, ModuleFinder.of(), finder.findAll().stream()
                    .map(mref -> mref.descriptor().name()).collect(Collectors.toSet()));
            ModuleLayer layer = parent.defineModulesWithOneLoader(config, ClassLoader.getSystemClassLoader());

            ServiceLoader<QualityRuleProvider> loader = ServiceLoader.load(layer, QualityRuleProvider.class);
            List<QualityRuleProvider> providers = loader.stream().map(ServiceLoader.Provider::get).collect(Collectors.toList());
            providers.forEach(p -> log.info("Loaded provider: {}", p.providerName()));
            return providers;
        } catch (Exception e) {
            log.warn("No plugins loaded from {} ({}). Proceeding with built-ins only.", pluginsDir, e.toString());
            return List.of(); // fallback
        }
    }
}

