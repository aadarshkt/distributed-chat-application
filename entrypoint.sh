set -e 

echo "Building jar with Maven " 

mvn clean package -DskipTest

echo "Building the docker image for thor" 

docker build -t thor-app .

echo "Starting Docker Compose" 

docker compose up --build