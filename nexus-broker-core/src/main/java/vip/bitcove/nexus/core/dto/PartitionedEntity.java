package vip.bitcove.nexus.core.dto;

public interface PartitionedEntity {

    String originTable();

    String partitionTable();

    String key();

}
