package com.project.red.module.auth.domain.user;

import com.project.red.buildingblock.domain.AggregateRoot;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.domain.Persistable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@Table(name = "users")
@EntityListeners(AuditingEntityListener.class)
@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends AggregateRoot implements Persistable<UserId> {
  @EmbeddedId
  @AttributeOverride(name = "value", column = @Column(name = "user_id"))
  @EqualsAndHashCode.Include
  private UserId id;

  @Embedded
  @AttributeOverride(name = "value", column = @Column(name = "email", nullable = false))
  private Email email;

  @Embedded
  @AttributeOverride(name = "value", column = @Column(name = "password", nullable = false))
  private EncodedPassword password;

  @Embedded
  @AttributeOverride(name = "value", column = @Column(name = "nickname", nullable = false))
  private Nickname nickname;

  @Enumerated(EnumType.STRING)
  @Column(name = "role", nullable = false)
  private UserRole role;

  @CreatedDate
  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt;

  @LastModifiedDate
  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  private User(
      @NonNull Email email,
      @NonNull EncodedPassword password,
      @NonNull Nickname nickname,
      @NonNull UserRole role,
      @NonNull EmailDuplicationChecker emailDuplicationChecker) {
    checkRule(new EmailUniquenessRule(email, emailDuplicationChecker));

    this.id = UserId.create();
    this.email = email;
    this.password = password;
    this.nickname = nickname;
    this.role = role;

    registerEvent(UserRegisteredEvent.of(id, role));
  }

  public static User registerAdmin(
      @NonNull Email email,
      @NonNull EncodedPassword password,
      @NonNull Nickname nickname,
      @NonNull EmailDuplicationChecker emailDuplicationChecker) {
    return new User(email, password, nickname, UserRole.ADMIN, emailDuplicationChecker);
  }

  public static User registerMember(
      @NonNull Email email,
      @NonNull EncodedPassword password,
      @NonNull Nickname nickname,
      @NonNull EmailDuplicationChecker emailDuplicationChecker) {
    return new User(email, password, nickname, UserRole.MEMBER, emailDuplicationChecker);
  }

  @Override
  public @NonNull UserId getId() {
    return id;
  }

  @Override
  public boolean isNew() {
    return createdAt == null;
  }

  public void changeNickname(@NonNull Nickname nickname) {
    this.nickname = nickname;
  }
}
