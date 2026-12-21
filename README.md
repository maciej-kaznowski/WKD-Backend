## Build requirements

Use JDK 25 for the full Gradle build and to run the server. The published `wkd-api` and `wkd-client` libraries target Java 11.

## Build and push the Docker image

With Docker running, JDK 25 selected, and the AWS CLI signed in to the account that owns the ECR repository, run from the project root:

```sh
./gradlew :wkd-server:dockerBuild

REGISTRY=644855675116.dkr.ecr.eu-central-1.amazonaws.com
TAG="$(date +%s)000"
aws ecr get-login-password --region eu-central-1 |
  docker login --username AWS --password-stdin "$REGISTRY"

docker tag wkd-server:latest "$REGISTRY/wkd-schedule:$TAG"
docker push "$REGISTRY/wkd-schedule:$TAG"
```

## Publishing to maven local

`:wkd-api` and `:wkd-client` can be published to maven local by running:

```shell
# Optionally clean the build
./gradlew clean

# Build (if required) and publish
./gradlew publishToMavenLocal

# Verify the artifacts exist in maven local
ls ~/.m2/repository/com/innercirclesoftware/wkd/
```

## OpenAPI/Swagger

swagger-ui is available under `/swagger/views/swagger-ui`. When running locally it is
at http://localhost:8080/swagger/views/swagger-ui

Other OpenAPI views, such as `redoc` and `rapidoc` can be enabled by editing `/wkd-server/build.gradle` as such:

```
kapt {
    arguments {
        arg("micronaut.openapi.views.spec", "redoc.enabled=true,rapidoc.enabled=true,swagger-ui.enabled=true,swagger-ui.theme=flattop")
    }
}
```
