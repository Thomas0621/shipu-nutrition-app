#!/bin/bash

#!/bin/bash

app_env=${1:-development}

# Development environment commands
dev_commands() {
    echo "Running development environment commands..."
    
    # Build the project with Maven
    echo "Building the project..."
    mvn clean package
    
    # Run the application
    echo "Starting the application..."
    java -cp target/classes com.shipu.Main
}

# Production environment commands
prod_commands() {
    echo "Running production environment commands..."
    
    # Clean build the project with Maven
    echo "Building the project for production..."
    mvn clean package -DskipTests
    
    # Run the application with production configuration
    echo "Starting the application in production mode..."
    java -jar target/diet-analysis-system.jar
}

# Check environment variables to determine the running environment
if [ "$app_env" = "production" ] || [ "$app_env" = "prod" ] ; then
    echo "Production environment detected"
    prod_commands
else
    echo "Development environment detected"
    dev_commands
fi
