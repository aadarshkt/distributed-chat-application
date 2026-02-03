package com.aadarsh.zookeeper;

import com.aadarsh.config.ConfigManager;
import com.aadarsh.mqtt.MqttRebalancer;
import io.dropwizard.lifecycle.Managed;
import lombok.extern.slf4j.Slf4j;
import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.CuratorFrameworkFactory;
import org.apache.curator.framework.recipes.cache.*;
import org.apache.curator.retry.ExponentialBackoffRetry;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class ClusterCoordinator implements Managed {

    private final CuratorFramework client;
    private CuratorCache cache;
    private final MqttRebalancer mqttRebalancer;
    private final ConfigManager configManager;

    private String myAssignedId;

    private static final String ROOT_PATH = "/mqtt-cluster/members";
    private static final String NODE_PREFIX = "node-";

    public ClusterCoordinator(MqttRebalancer mqttRebalancer, ConfigManager configManager) {
        this.mqttRebalancer = mqttRebalancer;
        this.configManager = configManager;
        //TODO: Get configuration from yml, configManger etc.
        this.client = CuratorFrameworkFactory.newClient(
                configManager.getZookeeperConfig().connectString,
                new ExponentialBackoffRetry(1000, 3)
        );
    }

    @Override
    public void start() throws Exception {
        client.start();

        String fullPathCreated = client.create()
                .creatingParentsIfNeeded()
                .withProtection()
                .withMode(org.apache.zookeeper.CreateMode.EPHEMERAL_SEQUENTIAL)
                .forPath(ROOT_PATH + "/" + NODE_PREFIX + Arrays.toString(new byte[0]));

        this.myAssignedId = fullPathCreated.substring(fullPathCreated.lastIndexOf('/') + 1);

        log.info("Zookeeper Registered me with ID: {}", myAssignedId);

        cache = CuratorCache.builder(client, ROOT_PATH).build();

        CuratorCacheListener listener = CuratorCacheListener.builder()
                .forCreates(node -> {
                    log.info("Node created: {}", node.getPath());
                    triggerRebalance();
                })
                .forDeletes(node -> {
                    log.info("Node deleted: {}", node.getPath());
                    triggerRebalance();
                })
                .forChanges((oldNode, newNode) -> {
                    log.info("Node changed: {}", newNode.getPath());
                    triggerRebalance();
                })
                .build();

        // 5. Register Listener and Start Cache
        cache.listenable().addListener(listener);
        cache.start();

        // Trigger initial rebalance manually to pick up existing nodes
        triggerRebalance();
    }

    private void triggerRebalance() {
        List<String> activeNodes = cache.stream()
                .map(ChildData::getPath) // Get full path: "/members/node-001"
                // Important: cache.stream() might include the root "/members" itself, exclude it
                .filter(path -> !path.equals("/members"))
                // Extract just the name: "node-001"
                .map(path -> path.substring(path.lastIndexOf('/') + 1))
                .filter(name -> name.contains("node-"))
                .sorted() // Always sort for Consistent Hashing
                .collect(Collectors.toList());

        mqttRebalancer.rebalance(activeNodes, this.myAssignedId);
    }

}
