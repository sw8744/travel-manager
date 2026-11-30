package kr.ac.konkuk.build;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;

/** JAR에 포함할 국가·도시 기본 데이터베이스를 빌드한다. */
public class DatabasePackager {
    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            throw new IllegalArgumentException("원본 DB와 출력 DB 경로를 지정하세요.");
        }
        Path source = Path.of(args[0]).toAbsolutePath().normalize();
        Path output = Path.of(args[1]).toAbsolutePath().normalize();
        if (!Files.isRegularFile(source)) {
            throw new IllegalArgumentException("원본 DB가 없습니다: " + source);
        }
        if (source.equals(output)) {
            throw new IllegalArgumentException("출력 DB는 원본 DB와 다른 경로여야 합니다.");
        }
        Files.createDirectories(output.getParent());
        Files.deleteIfExists(output);
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + output);
             PreparedStatement attach = conn.prepareStatement("ATTACH DATABASE ? AS source")) {
            attach.setString(1, source.toUri().toString() + "?mode=ro");
            attach.execute();
            conn.setAutoCommit(false);
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("CREATE TABLE countries AS SELECT * FROM source.countries");
                stmt.executeUpdate("CREATE TABLE cities AS SELECT * FROM source.cities");
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }
}
