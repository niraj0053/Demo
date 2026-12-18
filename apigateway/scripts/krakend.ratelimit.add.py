import argparse, json
from utils import load_json_file

def update_rate_limit(config, rate_limit_config):
    if config is None or rate_limit_config is None:
        return config
    
    for endpoint in config.get('endpoints', []):
        if 'extra_config' not in endpoint:
            endpoint['extra_config'] = {}
        endpoint['extra_config'].update(rate_limit_config)
    return config

def main():
    # Set up argument parser
    parser = argparse.ArgumentParser(description="Update krakend.json with rate limiting configuration.")
    parser.add_argument('-krakend_file', type=str, help="Path to the krakend.json file.")
    parser.add_argument('-output_file', type=str, help="Path to save the updated krakend.json file.")

    # Parse arguments
    args = parser.parse_args()

    # Load configurations
    krakend_config = load_json_file(args.krakend_file)
    rate_limit_config = load_json_file("./config/ratelimit.json")

    # Update krakend configuration with rate limiting settings
    updated_config = update_rate_limit(krakend_config, rate_limit_config)

    if updated_config is not None:
        # Write the updated configuration back to the file
        with open(args.output_file, 'w') as file:
            json.dump(updated_config, file, indent=2)
        print(f'Rate limiting configuration updated and saved to {args.output_file}')
    else:
        print("Error: Failed to update configuration due to previous errors.")

if __name__ == '__main__':
    main()

