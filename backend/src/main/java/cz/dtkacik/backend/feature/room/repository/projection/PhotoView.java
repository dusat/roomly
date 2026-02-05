package cz.dtkacik.backend.feature.room.repository.projection;

public interface PhotoView {
    String getContentType();
    byte[] getData();
}